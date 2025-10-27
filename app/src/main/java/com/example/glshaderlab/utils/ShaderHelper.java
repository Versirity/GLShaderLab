package com.example.glshaderlab.utils;

import android.content.Context;
import android.opengl.GLES32;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * 着色器帮助类
 * 用于编译和链接 OpenGL 着色器程序
 */
public class ShaderHelper {
    private static final String TAG = "ShaderHelper";

    /**
     * 编译着色器
     *
     * @param type 着色器类型 (GLES32.GL_VERTEX_SHADER 或 GLES32.GL_FRAGMENT_SHADER)
     * @param shaderCode 着色器源代码字符串
     * @return 编译后的着色器句柄，如果编译失败返回0
     */
    public static int compileShader(int type, String shaderCode) {
        // 1. 创建着色器对象
        int shader = GLES32.glCreateShader(type);

        if (shader == 0) {
            Log.e(TAG, "创建着色器失败");
            return 0;
        }

        // 2. 将着色器源代码加载到着色器对象中
        GLES32.glShaderSource(shader, shaderCode);

        // 3. 编译着色器
        GLES32.glCompileShader(shader);

        // 4. 检查编译状态
        final int[] compileStatus = new int[1];
        GLES32.glGetShaderiv(shader, GLES32.GL_COMPILE_STATUS, compileStatus, 0);

        // 5. 如果编译失败，输出错误日志并删除着色器
        if (compileStatus[0] == 0) {
            Log.e(TAG, "着色器编译失败: " + GLES32.glGetShaderInfoLog(shader));
            GLES32.glDeleteShader(shader);
            return 0;
        }

        return shader;
    }

    /**
     * 链接顶点着色器和片段着色器到一个程序
     *
     * @param vertexShader 顶点着色器句柄
     * @param fragmentShader 片段着色器句柄
     * @return 链接后的程序句柄，如果链接失败返回0
     */
    public static int linkProgram(int vertexShader, int fragmentShader) {
        // 1. 创建程序对象
        int program = GLES32.glCreateProgram();

        if (program == 0) {
            Log.e(TAG, "创建程序失败");
            return 0;
        }

        // 2. 将顶点着色器附加到程序
        GLES32.glAttachShader(program, vertexShader);

        // 3. 将片段着色器附加到程序
        GLES32.glAttachShader(program, fragmentShader);

        // 4. 链接程序
        GLES32.glLinkProgram(program);// 将两个着色器链接成可执行程序

        // 5. 检查链接状态
        final int[] linkStatus = new int[1];
        GLES32.glGetProgramiv(program, GLES32.GL_LINK_STATUS, linkStatus, 0);

        // 6. 如果链接失败，输出错误日志并删除程序
        if (linkStatus[0] == 0) {
            Log.e(TAG, "程序链接失败: " + GLES32.glGetProgramInfoLog(program));
            GLES32.glDeleteProgram(program);
            return 0;
        }

        return program;
    }

    /**
     * 验证程序是否有效
     *
     * @param program 程序句柄
     * @return 如果程序有效返回true，否则返回false
     */
    public static boolean validateProgram(int program) {
        GLES32.glValidateProgram(program);

        final int[] validateStatus = new int[1];
        GLES32.glGetProgramiv(program, GLES32.GL_VALIDATE_STATUS, validateStatus, 0);

        Log.d(TAG, "验证程序结果: " + validateStatus[0]
            + "\n日志: " + GLES32.glGetProgramInfoLog(program));

        return validateStatus[0] != 0;
    }

    /**
     * 构建完整的着色器程序
     * 这是一个便捷方法，将编译和链接步骤组合在一起
     *
     * @param vertexShaderCode 顶点着色器源代码
     * @param fragmentShaderCode 片段着色器源代码
     * @return 完整的着色器程序句柄，如果失败返回0
     */
    public static int buildProgram(String vertexShaderCode, String fragmentShaderCode) {
        // 1. 编译顶点着色器
        int vertexShader = compileShader(GLES32.GL_VERTEX_SHADER, vertexShaderCode);
        if (vertexShader == 0) {
            return 0;
        }

        // 2. 编译片段着色器
        int fragmentShader = compileShader(GLES32.GL_FRAGMENT_SHADER, fragmentShaderCode);
        if (fragmentShader == 0) {
            return 0;
        }

        // 3. 链接着色器程序
        int program = linkProgram(vertexShader, fragmentShader);
        if (program == 0) {
            return 0;
        }

        return program;
    }

    /**
     * 从 assets 目录读取着色器文件内容
     *
     * @param context 上下文，用于访问 assets
     * @param fileName 文件名（相对于 assets 目录的路径）
     * @return 文件内容字符串，如果读取失败返回 null
     */
    public static String readShaderFromAssets(Context context, String fileName) {
        StringBuilder shaderCode = new StringBuilder();
        InputStream inputStream = null;
        BufferedReader reader = null;

        try {
            // 1. 从 assets 打开文件输入流
            inputStream = context.getAssets().open(fileName);

            // 2. 创建 BufferedReader 用于按行读取
            reader = new BufferedReader(new InputStreamReader(inputStream));

            // 3. 逐行读取文件内容
            String line;
            while ((line = reader.readLine()) != null) {
                shaderCode.append(line).append('\n');
            }

        } catch (IOException e) {
            Log.e(TAG, "读取着色器文件失败: " + fileName, e);
            return null;
        } finally {
            // 4. 关闭资源
            try {
                if (reader != null) {
                    reader.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                Log.e(TAG, "关闭文件流失败", e);
            }
        }

        return shaderCode.toString();
    }

    /**
     * 从 assets 目录加载并构建着色器程序
     * 这是一个便捷方法，组合了读取文件、编译和链接的步骤
     *
     * @param context 上下文
     * @param vertexShaderFile 顶点着色器文件路径（相对于 assets）
     * @param fragmentShaderFile 片段着色器文件路径（相对于 assets）
     * @return 完整的着色器程序句柄，如果失败返回0
     */
    public static int buildProgramFromAssets(Context context, String vertexShaderFile, String fragmentShaderFile) {
        // 1. 读取顶点着色器文件
        String vertexShaderCode = readShaderFromAssets(context, vertexShaderFile);
        if (vertexShaderCode == null) {
            Log.e(TAG, "无法读取顶点着色器文件: " + vertexShaderFile);
            return 0;
        }

        // 2. 读取片段着色器文件
        String fragmentShaderCode = readShaderFromAssets(context, fragmentShaderFile);
        if (fragmentShaderCode == null) {
            Log.e(TAG, "无法读取片段着色器文件: " + fragmentShaderFile);
            return 0;
        }

        // 3. 构建着色器程序
        return buildProgram(vertexShaderCode, fragmentShaderCode);
    }
}