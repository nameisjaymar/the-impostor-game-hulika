package com.hulika.app.util

object RoomCodeGenerator {
    private val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun generate(): String {
        return (1..Constants.ROOM_CODE_LENGTH)
            .map { chars.random() }
            .joinToString("")
    }
}
