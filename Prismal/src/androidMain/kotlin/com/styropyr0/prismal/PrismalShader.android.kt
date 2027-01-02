package com.styropyr0.prismal

import android.annotation.SuppressLint
import android.graphics.RuntimeShader
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.toArgb

@SuppressLint("NewApi")
actual fun PrismalShader(shaderString: String): PrismalShader =
    PrismalShaderHost(RuntimeShader(shaderString))

actual fun PrismalShader.asComposeShader(): Shader = asPrismalShaderHost()

/** Returns the underlying platform [RuntimeShader]. Requires API 33+. */
fun PrismalShader.asPrismalShaderHost(): RuntimeShader = (this as PrismalShaderHost).shader

@SuppressLint("NewApi")
internal class PrismalShaderHost(val shader: RuntimeShader) : PrismalShader {
    // Last uploaded values, so an unchanged uniform is not re-uploaded on
    // every effect rebuild. The compiled program itself is cached by
    // PrismalShaderCache for the life of the surface.
    private val floatUniforms = mutableMapOf<String, FloatArray>()
    private val intUniforms = mutableMapOf<String, IntArray>()
    private val colorUniforms = mutableMapOf<String, Int>()

    private fun uploadFloat(name: String, values: FloatArray) {
        val previous = floatUniforms[name]
        if (previous != null && previous.contentEquals(values)) return
        floatUniforms[name] = values.copyOf()
        shader.setFloatUniform(name, values)
    }

    private fun uploadInt(name: String, values: IntArray) {
        val previous = intUniforms[name]
        if (previous != null && previous.contentEquals(values)) return
        intUniforms[name] = values.copyOf()
        shader.setIntUniform(name, values)
    }

    override fun setFloatUniform(name: String, value: Float) =
        uploadFloat(name, floatArrayOf(value))

    override fun setFloatUniform(name: String, value1: Float, value2: Float) =
        uploadFloat(name, floatArrayOf(value1, value2))

    override fun setFloatUniform(name: String, value1: Float, value2: Float, value3: Float) =
        uploadFloat(name, floatArrayOf(value1, value2, value3))

    override fun setFloatUniform(name: String, value1: Float, value2: Float, value3: Float, value4: Float) =
        uploadFloat(name, floatArrayOf(value1, value2, value3, value4))

    override fun setFloatUniform(name: String, values: FloatArray) =
        uploadFloat(name, values)

    override fun setIntUniform(name: String, value: Int) =
        uploadInt(name, intArrayOf(value))

    override fun setIntUniform(name: String, value1: Int, value2: Int) =
        uploadInt(name, intArrayOf(value1, value2))

    override fun setIntUniform(name: String, value1: Int, value2: Int, value3: Int) =
        uploadInt(name, intArrayOf(value1, value2, value3))

    override fun setIntUniform(name: String, value1: Int, value2: Int, value3: Int, value4: Int) =
        uploadInt(name, intArrayOf(value1, value2, value3, value4))

    override fun setIntUniform(name: String, values: IntArray) =
        uploadInt(name, values)

    override fun setColorUniform(name: String, color: Color) {
        val argb = color.toArgb()
        if (colorUniforms[name] == argb) return
        colorUniforms[name] = argb
        shader.setColorUniform(name, argb)
    }
}
