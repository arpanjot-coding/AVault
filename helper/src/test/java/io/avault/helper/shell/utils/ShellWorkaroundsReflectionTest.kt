/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell.utils

import android.os.Parcel
import org.junit.Assert.assertEquals
import org.junit.Test

class ShellWorkaroundsReflectionTest {

    @Test
    fun nativeSetupParamTypesPostBaklava_hasTwelveParametersIncludingBufferSizeInBytes() {
        val channelMasksPlaceholder = Any::class.java
        val paramTypes = ShellWorkarounds.nativeSetupParamTypesPostBaklava(channelMasksPlaceholder)

        assertEquals(12, paramTypes.size)
        assertEquals(Any::class.java, paramTypes[0])
        assertEquals(Any::class.java, paramTypes[1])
        assertEquals(IntArray::class.java, paramTypes[2])
        assertEquals(channelMasksPlaceholder, paramTypes[3])
        assertEquals(Int::class.javaPrimitiveType, paramTypes[4])
        assertEquals(Int::class.javaPrimitiveType, paramTypes[5])
        // Index 6 corresponds to bufferSizeInBytes passed to AudioRecord.native_setup.
        assertEquals(Int::class.javaPrimitiveType, paramTypes[6])
        assertEquals(IntArray::class.java, paramTypes[7])
        assertEquals(Parcel::class.java, paramTypes[8])
        assertEquals(Long::class.javaPrimitiveType, paramTypes[9])
        assertEquals(Int::class.javaPrimitiveType, paramTypes[10])
        assertEquals(Int::class.javaPrimitiveType, paramTypes[11])
    }
}
