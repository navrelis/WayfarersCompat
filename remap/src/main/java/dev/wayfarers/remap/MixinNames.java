/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.remap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * The names in a mixin that the general renaming does not see: the targets its annotations hold as strings, and the members it
 * shadows, which to the bytecode belong to the mixin. The mods ship no refmap, so without this Mixin finds none of their targets.
 */
final class MixinNames {
    private static final String MIXIN = "Lorg/spongepowered/asm/mixin/Mixin;";
    private static final String SHADOW = "Lorg/spongepowered/asm/mixin/Shadow;";
    private static final String OVERWRITE = "Lorg/spongepowered/asm/mixin/Overwrite;";
    private static final String ACCESSOR = "Lorg/spongepowered/asm/mixin/gen/Accessor;";
    private static final String INVOKER = "Lorg/spongepowered/asm/mixin/gen/Invoker;";
    private static final String INJECT = "Lorg/spongepowered/asm/mixin/injection/Inject;";
    private static final String CALLBACK_INFO = "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo";

    private final ClassNode mixin;
    private final Renamer renamer;
    private final Consumer<String> unsupported;
    // The classes this is mixed into, in Mojang names.
    private final List<String> targets;

    private MixinNames(ClassNode mixin, Renamer renamer, Consumer<String> unsupported) {
        this.mixin = mixin;
        this.renamer = renamer;
        this.unsupported = unsupported;
        this.targets = targets(mixin);
    }

    static boolean isMixin(ClassNode node) {
        return annotations(node.visibleAnnotations, node.invisibleAnnotations).anyMatch(it -> it.desc.equals(MIXIN));
    }

    static void rename(ClassNode mixin, Renamer renamer, Consumer<String> unsupported) {
        MixinNames names = new MixinNames(mixin, renamer, unsupported);
        names.renameStringTargets();
        for (MethodNode method : mixin.methods)
            annotations(method.visibleAnnotations).forEach(it -> names.renameAnnotation(it, method));
        names.renameShadows();
    }

    private static List<String> targets(ClassNode mixin) {
        AnnotationNode annotation = annotations(mixin.visibleAnnotations, mixin.invisibleAnnotations).filter(it -> it.desc.equals(MIXIN)).findFirst().orElseThrow();
        List<String> names = new ArrayList<>();
        for (Object type : list(value(annotation, "value")))
            names.add(((Type) type).getInternalName());
        for (Object name : list(value(annotation, "targets")))
            names.add(Names.unmapClass(withoutDescriptor((String) name)));
        return names;
    }

    // `@Mixin(targets = "...")` names its targets as strings.
    private void renameStringTargets() {
        annotations(mixin.invisibleAnnotations).filter(it -> it.desc.equals(MIXIN) && value(it, "targets") != null).forEach(it ->
            setValue(it, "targets", map(value(it, "targets"), name -> Names.mapClass(withoutDescriptor(name)))));
    }

    private void renameAnnotation(AnnotationNode annotation, MethodNode method) {
        if (annotation.desc.equals(ACCESSOR) || annotation.desc.equals(INVOKER)) {
            renameAccessor(annotation, method);
            return;
        }

        String injector = annotation.desc.equals(INJECT) ? method.desc : null;
        if (value(annotation, "method") != null)
            setValue(annotation, "method", map(value(annotation, "method"), it -> renameSelector(it, injector)));
        for (Object at : list(value(annotation, "at")))
            renameAt(at, injector);
        for (Object slice : list(value(annotation, "slice"))) {
            if (slice instanceof AnnotationNode node && node.values != null)
                node.values.forEach(at -> renameAt(at, injector));
        }
    }

    private void renameAccessor(AnnotationNode annotation, MethodNode method) {
        // Without a value the name comes from the method: getFoo / callFoo -> foo.
        String member = (String) value(annotation, "value");
        if (member == null) {
            String prefix = Stream.of("get", "set", "is", "invoke", "call").filter(method.name::startsWith).findFirst().orElse("");
            member = method.name.substring(prefix.length());
            if (!member.equals(member.toUpperCase(Locale.ROOT)))
                member = Character.toLowerCase(member.charAt(0)) + member.substring(1);
        }

        // With the type, which tells a field from a method.
        if (annotation.desc.equals(INVOKER))
            member += method.desc;
        else if (method.desc.endsWith(")V"))
            member += ":" + method.desc.substring(1, method.desc.length() - 2);
        else
            member += ":" + method.desc.substring(2);

        // Only the name, without descriptor.
        setValue(annotation, "value", renameTarget(member, null).split("[:(]", 2)[0]);
    }

    private void renameAt(Object value, String injector) {
        if (!(value instanceof AnnotationNode at))
            return;
        if (value(at, "desc") != null)
            unsupported.accept("\"desc\" on an injection point");
        if (value(at, "target") instanceof String target)
            setValue(at, "target", renameSelector(target, injector));
    }

    private String renameSelector(String selector, String injector) {
        if (selector.contains("*"))
            unsupported.accept("the wildcard selector \"" + selector + "\"");
        return renameTarget(selector, injector);
    }

    // A target is "Lowner;name(desc)ret", "Lowner;name:desc" or "owner.name...", where owner and descriptor may be missing.
    private String renameTarget(String value, String injector) {
        // A class alone, or a constructor descriptor, as `@At("NEW")` takes them.
        if (value.contains("/") && !value.startsWith("L") && value.chars().noneMatch(it -> ";(:".indexOf(it) != -1))
            return Names.mapClass(value);
        if (value.startsWith("(") && value.endsWith(";"))
            return Names.mapDescriptor(value);

        int dot = value.lastIndexOf('.');
        String owner = null;
        if (value.startsWith("L") && value.contains(";"))
            owner = value.substring(1, value.indexOf(';'));
        else if (dot != -1)
            owner = value.substring(0, dot).replace('.', '/');
        String member = dot != -1 ? value.substring(dot + 1) : owner != null ? value.substring(owner.length() + 2) : value;

        String mappedOwner = owner == null || owner.isEmpty() ? "" : "L" + Names.mapClass(owner) + ";";
        List<String> owners = new ArrayList<>(targets);
        if (!mappedOwner.isEmpty())
            owners.addFirst(owner);

        int colon = member.indexOf(':');
        if (colon != -1) {
            String name = member.substring(0, colon), descriptor = member.substring(colon + 1);
            return mappedOwner + fieldName(owners, name, descriptor) + ":" + Names.mapDescriptor(descriptor);
        }

        int bracket = member.indexOf('(');
        if (bracket != -1) {
            String name = member.substring(0, bracket), descriptor = member.substring(bracket);
            return mappedOwner + methodName(owners, name, descriptor) + Names.mapDescriptor(descriptor);
        }

        // Only a name, e.g. method = "tick": take it from the table, where a target class declares it.
        for (String target : targets) {
            String mapped = overload(target, member, injector);
            if (mapped != null)
                return mappedOwner + mapped;
        }
        return mappedOwner + member;
    }

    private String fieldName(List<String> owners, String name, String descriptor) {
        return owners.stream().map(it -> renamer.mapFieldName(it, name, descriptor)).filter(it -> !it.equals(name)).findFirst().orElse(name);
    }

    private String methodName(List<String> owners, String name, String descriptor) {
        return owners.stream().map(it -> renamer.mapMethodName(it, name, descriptor)).filter(it -> !it.equals(name)).findFirst().orElse(name);
    }

    // Several overloads can share a name. An @Inject handler starts with the parameters of the method it wants.
    private String overload(String target, String name, String injector) {
        var overloads = renamer.members.methods.getOrDefault(target, Map.of()).entrySet().stream().filter(it -> it.getKey().startsWith(name + "(")).toList();
        if (overloads.size() > 1 && injector != null) {
            int end = injector.indexOf(CALLBACK_INFO);
            String wanted = name + (end == -1 ? injector : injector.substring(0, end));
            // A client class is not there on a server.
            byte[] bytes = renamer.hierarchy.read(target);
            ClassNode node = new ClassNode();
            if (bytes != null)
                new ClassReader(bytes).accept(node, ClassReader.SKIP_CODE);
            for (var overload : overloads) {
                String descriptor = Names.mapDescriptor(overload.getKey().substring(name.length()));
                if (overload.getKey().startsWith(wanted) && node.methods.stream().anyMatch(it -> it.name.equals(overload.getValue()) && it.desc.equals(descriptor)))
                    return overload.getValue();
            }
        }
        return overloads.isEmpty() ? null : overloads.getFirst().getValue();
    }

    // `@Shadow` and `@Overwrite` members get the names they have in the target class, and so do the mixin's own uses of them.
    private void renameShadows() {
        Map<String, String> fields = new HashMap<>();
        Map<String, String> methods = new HashMap<>();

        for (FieldNode field : mixin.fields) {
            if (isShadow(annotations(field.visibleAnnotations, field.invisibleAnnotations))) {
                String name = fieldName(targets, field.name, field.desc);
                fields.put(field.name, name);
                field.name = name;
            }
        }
        for (MethodNode method : mixin.methods) {
            if (isShadow(annotations(method.visibleAnnotations, method.invisibleAnnotations))) {
                String name = methodName(targets, method.name, method.desc);
                methods.put(method.name + method.desc, name);
                method.name = name;
            }
        }

        for (MethodNode method : mixin.methods) {
            for (AbstractInsnNode insn : method.instructions) {
                if (insn instanceof FieldInsnNode field) {
                    field.name = fields.getOrDefault(field.name, field.name);
                } else if (insn instanceof MethodInsnNode call) {
                    call.name = methods.getOrDefault(call.name + call.desc, call.name);
                } else if (insn instanceof InvokeDynamicInsnNode lambda) {
                    // A method reference to a shadowed method.
                    for (int i = 0; i < lambda.bsmArgs.length; i++) {
                        if (lambda.bsmArgs[i] instanceof Handle handle && handle.getOwner().equals(mixin.name)) {
                            String name = methods.getOrDefault(handle.getName() + handle.getDesc(), handle.getName());
                            lambda.bsmArgs[i] = new Handle(handle.getTag(), handle.getOwner(), name, handle.getDesc(), handle.isInterface());
                        }
                    }
                }
            }
        }
    }

    private static boolean isShadow(Stream<AnnotationNode> annotations) {
        return annotations.anyMatch(it -> it.desc.equals(SHADOW) || it.desc.equals(OVERWRITE));
    }

    @SafeVarargs
    private static Stream<AnnotationNode> annotations(List<AnnotationNode>... lists) {
        return Stream.of(lists).filter(it -> it != null).flatMap(List::stream);
    }

    private static String withoutDescriptor(String name) {
        return name.startsWith("L") && name.endsWith(";") ? name.substring(1, name.length() - 1) : name;
    }

    // An annotation holds its values as a list: name, value, name, value ...
    private static Object value(AnnotationNode annotation, String name) {
        for (int i = 0; annotation.values != null && i < annotation.values.size(); i += 2) {
            if (annotation.values.get(i).equals(name))
                return annotation.values.get(i + 1);
        }
        return null;
    }

    private static void setValue(AnnotationNode annotation, String name, Object value) {
        if (annotation.values == null)
            annotation.values = new ArrayList<>();
        for (int i = 0; i < annotation.values.size(); i += 2) {
            if (annotation.values.get(i).equals(name)) {
                annotation.values.set(i + 1, value);
                return;
            }
        }
        annotation.values.add(name);
        annotation.values.add(value);
    }

    private static List<?> list(Object value) {
        return value == null ? List.of() : value instanceof List<?> list ? list : List.of(value);
    }

    private static List<String> map(Object names, UnaryOperator<String> mapping) {
        return new ArrayList<>(list(names).stream().map(it -> mapping.apply((String) it)).toList());
    }
}
