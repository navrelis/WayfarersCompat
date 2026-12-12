"""Writes the static vanilla widening for the access transformers of ModLock's four NeoForge mods, from the mods' jars:
the last section of src/main/resources/wayfarers_compat.classtweaker, and the list of covered AT lines
(src/main/resources/wayfarers_compat.at-covered.txt) that AccessTransformerLoader checks at startup. Run from the repository root.

    py -3 tools/accesswidener/neo-mods-widener.py <Loom's named minecraft-merged jar> <mod jar>...
"""
import re
import struct
import sys
import zipfile

WIDENER = "src/main/resources/wayfarers_compat.classtweaker"
COVERED = "src/main/resources/wayfarers_compat.at-covered.txt"
MARKER = "# Access transformers of the four NeoForge mods"
HEADER = [
    MARKER + " ModLock allows, widened before Mixin reads any class (a widening at Knit's",
    "# preLaunch scan comes after Mixin has read its targets). Written by tools/accesswidener/neo-mods-widener.py; renew it when ModLock",
    "# changes a jar.",
]


def members(data):
    """The declared fields and methods of a class file, as two lists of (name, descriptor)."""
    pool, pos, i = {}, 10, 1
    count = struct.unpack_from(">H", data, 8)[0]
    while i < count:
        tag = data[pos]
        if tag == 1:
            length = struct.unpack_from(">H", data, pos + 1)[0]
            pool[i] = data[pos + 3:pos + 3 + length].decode("utf-8", "replace")
            pos += 3 + length
        else:
            pos += {3: 5, 4: 5, 5: 9, 6: 9, 7: 3, 8: 3, 15: 4, 16: 3, 19: 3, 20: 3}.get(tag, 5)
            i += tag in (5, 6)  # long and double take two slots
        i += 1
    pos += 8 + 2 * struct.unpack_from(">H", data, pos + 6)[0]
    result = []
    for _ in range(2):
        found = []
        n = struct.unpack_from(">H", data, pos)[0]
        pos += 2
        for _ in range(n):
            _, name, desc, attributes = struct.unpack_from(">4H", data, pos)
            found.append((pool[name], pool[desc]))
            pos += 8
            for _ in range(attributes):
                pos += 6 + struct.unpack_from(">I", data, pos + 2)[0]
        result.append(found)
    return result


def widenings(game, parts):
    """The classTweaker lines for one AT line; empty if it names nothing in the game (stale SRG names)."""
    owner = parts[1].replace(".", "/")
    try:
        fields, methods = members(game.read(owner + ".class"))
    except KeyError:
        return []
    if len(parts) == 2:
        return [f"accessible class {owner}", f"extendable class {owner}"]
    name, paren, rest = parts[2].partition("(")
    if not paren:
        return [f"{access} field {owner} {f} {d}" for f, d in fields if name in ("*", f) for access in ("accessible", "mutable")]
    desc = "(" + rest
    return [f"{access} method {owner} {m} {d}" for m, d in methods
            if m != "<clinit>" and name in ("*", m) and desc in ("()" if name == "*" else d, d)
            for access in ("accessible", "extendable")]


def main(game_jar, mod_jars):
    lines, covered = [], []
    with zipfile.ZipFile(game_jar) as game:
        for path in mod_jars:
            with zipfile.ZipFile(path) as mod:
                transformer = mod.read("META-INF/accesstransformer.cfg").decode("utf-8")
            for line in transformer.splitlines():
                parts = line.split("#")[0].split()
                if not parts or not re.match(r"(net\.minecraft|com\.mojang)\.", parts[1]):
                    continue
                covered.append(" ".join(parts))
                found = widenings(game, parts)
                if not found:
                    print(f"matches nothing: {' '.join(parts)}", file=sys.stderr)
                lines += [w for w in found if w not in lines]

    with open(WIDENER, encoding="utf-8", newline="") as f:
        text = f.read()
    newline = "\r\n" if "\r\n" in text else "\n"
    with open(WIDENER, "w", encoding="utf-8", newline="") as f:
        f.write(text[:text.index(MARKER)] + newline.join(HEADER + lines) + newline)
    with open(COVERED, "w", encoding="utf-8", newline="") as f:
        f.write(newline.join(dict.fromkeys(covered)) + newline)
    print(f"{len(lines)} widenings from {len(dict.fromkeys(covered))} access transformer lines")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2:])
