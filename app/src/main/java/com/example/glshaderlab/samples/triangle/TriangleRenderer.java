package com.example.glshaderlab.samples.triangle;

import android.content.Context;
import android.opengl.GLES32;
import android.opengl.GLSurfaceView;

import com.example.glshaderlab.utils.ShaderHelper;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * 三角形渲染器 (OpenGL ES 3.2)
 * 负责绘制一个彩色三角形
 * 使用现代 OpenGL ES 3.2 API 和 GLSL 3.20 ES 着色器
 */
public class TriangleRenderer implements GLSurfaceView.Renderer {

    // 上下文对象，用于访问 assets 中的着色器文件
    private final Context context;

    // 三角形的顶点坐标
    // OpenGL 使用标准化设备坐标（NDC）：X, Y, Z 范围都是 -1.0 到 1.0
    // (0, 0) 是屏幕中心
    private final float[] triangleCoords = {
            // X     Y     Z
            0.0f,  0.5f, 0.0f,  // 顶部顶点
           -0.5f, -0.5f, 0.0f,  // 左下顶点
            0.5f, -0.5f, 0.0f   // 右下顶点
    };

    // 三角形每个顶点的颜色 (RGBA)
    // 每个顶点可以有不同的颜色，OpenGL 会自动在顶点之间插值
    private final float[] triangleColors = {
            // R    G    B    A
            1.0f, 0.0f, 0.0f, 1.0f,  // 红色 - 顶部顶点
            0.0f, 1.0f, 0.0f, 1.0f,  // 绿色 - 左下顶点
            0.0f, 0.0f, 1.0f, 1.0f   // 蓝色 - 右下顶点
    };

    // 顶点缓冲区 - 用于存储顶点坐标数据
    private FloatBuffer vertexBuffer;

    // 颜色缓冲区 - 用于存储顶点颜色数据
    private FloatBuffer colorBuffer;

    // OpenGL 程序句柄
    private int program;

    // 着色器属性位置
    // 在 OpenGL ES 3.0+，我们在着色器中使用 layout(location = X) 明确指定位置
    // 因此可以直接使用这些常量，不需要运行时查询
    private static final int POSITION_ATTRIBUTE_LOCATION = 0;  // 对应着色器中的 layout(location = 0)
    private static final int COLOR_ATTRIBUTE_LOCATION = 1;     // 对应着色器中的 layout(location = 1)

    // 每个顶点的坐标数量（X, Y, Z）
    private static final int COORDS_PER_VERTEX = 3;

    // 每个顶点的颜色分量数量（R, G, B, A）
    private static final int COLORS_PER_VERTEX = 4;

    // 顶点数量
    private final int vertexCount = triangleCoords.length / COORDS_PER_VERTEX;

    /**
     * 构造函数
     *
     * @param context 上下文，用于读取 assets 中的着色器文件
     */
    public TriangleRenderer(Context context) {
        this.context = context;
        // 初始化顶点坐标缓冲区
        // ByteBuffer.allocateDirect() 分配本地内存，不会被垃圾回收
        vertexBuffer = ByteBuffer.allocateDirect(triangleCoords.length * 4)  // 4 字节 per float
                .order(ByteOrder.nativeOrder())  // 使用设备硬件的字节序
                .asFloatBuffer();                // 创建 FloatBuffer
        vertexBuffer.put(triangleCoords);        // 将坐标数据复制到缓冲区
        vertexBuffer.position(0);                // 设置缓冲区位置为起始位置

        // 初始化颜色缓冲区
        colorBuffer = ByteBuffer.allocateDirect(triangleColors.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        colorBuffer.put(triangleColors);
        colorBuffer.position(0);
    }

    /**
     * Surface 创建时调用
     * 在这里进行 OpenGL 的初始化工作
     */
    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        // 设置清屏颜色为白色 (R, G, B, A)
        GLES32.glClearColor(1.0f, 1.0f, 1.0f, 1.0f);

        // 从 assets 目录加载并编译着色器程序
        // 着色器文件位于 app/src/main/assets/shaders/triangle/ 目录下
        // 使用 GLSL 3.20 ES 版本的着色器
        program = ShaderHelper.buildProgramFromAssets(
                context,
                "shaders/triangle/vertex.glsl",      // 顶点着色器文件（GLSL 3.20 ES）
                "shaders/triangle/fragment.glsl"     // 片段着色器文件（GLSL 3.20 ES）
        );

        // 在 OpenGL ES 3.0+ 中，由于我们在着色器中使用了 layout(location = X)
        // 明确指定了属性位置，所以不需要再使用 glGetAttribLocation 查询
        // 可以直接使用 POSITION_ATTRIBUTE_LOCATION 和 COLOR_ATTRIBUTE_LOCATION 常量
    }

    /**
     * Surface 大小改变时调用
     * 通常在屏幕旋转或窗口大小改变时调用
     */
    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        // 设置 OpenGL 视口的大小，与屏幕大小一致
        GLES32.glViewport(0, 0, width, height);
    }

    /**
     * 绘制每一帧时调用
     * 这是实际渲染图形的地方
     */
    @Override
    public void onDrawFrame(GL10 gl) {
        // 1. 清空屏幕
        // 使用之前设置的清屏颜色清空颜色缓冲区
        GLES32.glClear(GLES32.GL_COLOR_BUFFER_BIT);

        // 2. 使用着色器程序
        GLES32.glUseProgram(program);

        // 3. 启用顶点位置属性数组
        // 使用着色器中 layout(location = 0) 指定的位置
        GLES32.glEnableVertexAttribArray(POSITION_ATTRIBUTE_LOCATION);

        // 4. 将顶点位置数据传递给着色器
        // 参数说明：
        // - POSITION_ATTRIBUTE_LOCATION: 属性位置（对应着色器中的 layout(location = 0)）
        // - COORDS_PER_VERTEX: 每个顶点的坐标数量（3 = X,Y,Z）
        // - GLES32.GL_FLOAT: 数据类型
        // - false: 不需要归一化
        // - 0: 步长为0表示数据紧密排列
        // - vertexBuffer: 数据缓冲区
        GLES32.glVertexAttribPointer(
                POSITION_ATTRIBUTE_LOCATION,
                COORDS_PER_VERTEX,
                GLES32.GL_FLOAT,
                false,
                0,
                vertexBuffer
        );

        // 5. 启用顶点颜色属性数组
        // 使用着色器中 layout(location = 1) 指定的位置
        GLES32.glEnableVertexAttribArray(COLOR_ATTRIBUTE_LOCATION);

        // 6. 将顶点颜色数据传递给着色器
        GLES32.glVertexAttribPointer(
                COLOR_ATTRIBUTE_LOCATION,
                COLORS_PER_VERTEX,
                GLES32.GL_FLOAT,
                false,
                0,
                colorBuffer
        );

        // 7. 绘制三角形
        // 参数说明：
        // - GLES32.GL_TRIANGLES: 绘制三角形
        // - 0: 从第一个顶点开始
        // - vertexCount: 顶点数量（3个）
        GLES32.glDrawArrays(GLES32.GL_TRIANGLES, 0, vertexCount);

        // 8. 禁用顶点属性数组
        // 完成绘制后禁用属性数组是良好的实践
        GLES32.glDisableVertexAttribArray(POSITION_ATTRIBUTE_LOCATION);
        GLES32.glDisableVertexAttribArray(COLOR_ATTRIBUTE_LOCATION);
    }
}