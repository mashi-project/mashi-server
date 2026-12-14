package com.mashiverse.data.models.composite

data class Composite(
    val bytes: ByteArray,
    val length: Long
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Composite

        if (length != other.length) return false
        if (!bytes.contentEquals(other.bytes)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = length.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}
