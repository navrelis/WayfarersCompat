/*
 * Changed by the Wayfarer's Compat project between 2026-09-29 and 2026-12-12; see docs/CHANGES.md.
 * Based on Kilt by KiltMC (https://github.com/KiltMC/Kilt). Licensed under the GNU LGPL 2.1.
 */

package dev.wayfarers.compat.util

class DefaultedHashMap<K, V>(capacity: Int, factor: Float) : HashMap<K, V>(capacity, factor) {
    var defaultValue: V? = null

    override fun get(key: K): V? {
        return super.get(key) ?: defaultValue
    }
}