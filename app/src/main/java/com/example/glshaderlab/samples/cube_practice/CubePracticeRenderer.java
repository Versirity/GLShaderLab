package com.example.glshaderlab.samples.cube_practice;

import android.content.Context;
import android.opengl.GLES32;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import com.example.glshaderlab.utils.ShaderHelper;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * 立方体练习 - Renderer
 *
 * 学习目标：
 * 1. 定义立方体几何（顶点、颜色、索引）
 * 2. 编写和使用 shader
 * 3. 实现 MVP 矩阵变换
 * 4. 设置 OpenGL 渲染状态
 * 5. 实现动画
 */
public class CubePracticeRenderer implements GLSurfaceView.Renderer {

    private Context context;

    // ========== 常量定义 ==========
    private static final int COORDS_PER_VERTEX = 3;  // X, Y, Z
    private static final int COLORS_PER_VERTEX = 4;  // R, G, B, A
    private static final int POSITION_ATTRIBUTE_LOCATION = 0;
    private static final int COLOR_ATTRIBUTE_LOCATION = 1;

    // ========== 步骤1: 定义立方体顶点数据 ==========
    // TODO: 定义立方体的 8 个顶点坐标
    // 提示：立方体中心在原点，边长为1.0，范围从 -0.5 到 0.5
    // 前面4个顶点 (Z = 0.5)，后面4个顶点 (Z = -0.5)
    private final float[] cubeVertices = {
            // 前面 4 个顶点 (Z = 0.5)
            -0.5f,  0.5f,  0.5f,  // 左上前
             0.5f,  0.5f,  0.5f,  // 右上前
            -0.5f, -0.5f,  0.5f,  // 左下前
             0.5f, -0.5f,  0.5f,  // 右下前
            // TODO: 左上前 (-0.5, 0.5, 0.5)
            // TODO: 右上前 (0.5, 0.5, 0.5)
            // TODO: 左下前 (-0.5, -0.5, 0.5)
            // TODO: 右下前 (0.5, -0.5, 0.5)

            // 后面 4 个顶点 (Z = -0.5)
            -0.5f,  0.5f, -0.5f,  // 左上后
             0.5f,  0.5f, -0.5f,  // 右上后
            -0.5f, -0.5f, -0.5f,
             0.5f, -0.5f, -0.5f   // 右下后
            // TODO: 左上后 (-0.5, 0.5, -0.5)
            // TODO: 右上后 (0.5, 0.5, -0.5)
            // TODO: 左下后 (-0.5, -0.5, -0.5)
            // TODO: 右下后 (0.5, -0.5, -0.5)
    };

    // ========== 步骤2: 定义顶点颜色 ==========
    // TODO: 为每个顶点定义颜色 (RGBA, 每个值 0.0-1.0)
    // 提示：可以使用不同颜色，比如红、绿、蓝、黄、品红、青、白、灰
    private final float[] cubeColors = {
            // 顶点 0: 红色
            // TODO: 1.0f, 0.0f, 0.0f, 1.0f
            1.0f, 0.0f, 0.0f, 1.0f,
            // 顶点 1: 绿色
            // TODO
            0.0f, 1.0f, 0.0f, 1.0f,

            // 顶点 2: 蓝色
            // TODO
            0.0f, 0.0f, 1.0f, 1.0f,

            // 顶点 3: 黄色
            // TODO
            1.0f, 1.0f, 0.0f, 1.0f,

            // 顶点 4: 品红
            // TODO
            1.0f, 0.0f, 1.0f, 1.0f,

            // 顶点 5: 青色
            // TODO
            0.0f, 1.0f, 1.0f, 1.0f,

            // 顶点 6: 白色
            // TODO
            1.0f, 1.0f, 1.0f, 1.0f,

            // 顶点 7: 灰色
            // TODO
            0.5f, 0.5f, 0.5f, 1.0f
    };

    // ========== 步骤3: 定义索引数组 ==========
    // TODO: 定义 36 个索引（6个面 × 每面2个三角形 × 每三角形3个顶点）
    // 提示：确保顶点顺序为逆时针（CCW），以便背面剔除正确工作
    private final byte[] cubeIndices = {
            // 前面 (索引 0,1,2,3)
            // TODO: 第一个三角形, 第二个三角形
            0,2,1,
            1,2,3,

            // 右面 (索引 1,3,5,7)
            // TODO


            // 后面 (索引 5,7,4,6)
            // TODO

            // 左面 (索引 4,6,0,2)
            // TODO

            // 上面 (索引 4,0,5,1)
            // TODO

            // 下面 (索引 2,6,3,7)
            // TODO
    };

    // ========== Buffer 对象 ==========
    private FloatBuffer vertexBuffer;
    private FloatBuffer colorBuffer;
    private ByteBuffer indexBuffer;

    // ========== Shader 程序和变量 ==========
    private int program;
    private int mvpMatrixUniformLocation;

    // ========== MVP 矩阵 ==========
    private float[] modelMatrix = new float[16];        // 模型矩阵
    private float[] viewMatrix = new float[16];         // 视图矩阵
    private float[] projectionMatrix = new float[16];   // 投影矩阵
    private float[] tempMatrix = new float[16];         // 临时矩阵
    private float[] mvpMatrix = new float[16];          // 最终 MVP 矩阵

    // ========== 动画变量 ==========
    private float angleX = 0f;  // X 轴旋转角度
    private float angleY = 0f;  // Y 轴旋转角度

    public CubePracticeRenderer(Context context) {
        this.context = context;
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        // ========== 步骤4: 初始化 Buffer ==========
        // TODO: 创建 vertexBuffer
        // 提示：使用 ByteBuffer.allocateDirect，设置 nativeOrder，转换为 FloatBuffer
        // vertexBuffer = ByteBuffer.allocateDirect(cubeVertices.length * 4)
        //         .order(ByteOrder.nativeOrder())
        //         .asFloatBuffer();
        // vertexBuffer.put(cubeVertices).position(0);
        vertexBuffer = ByteBuffer.allocateDirect(cubeVertices.length*4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        vertexBuffer.put(cubeVertices).position(0);

        // TODO: 创建 colorBuffer（方法同上）
        colorBuffer = ByteBuffer.allocateDirect(cubeVertices.length*4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        colorBuffer.put(cubeColors).position(0);

        // TODO: 创建 indexBuffer（注意这个是 ByteBuffer，不需要转换）
        indexBuffer = ByteBuffer.allocateDirect(cubeIndices.length).order(ByteOrder.nativeOrder());
        indexBuffer.put(cubeIndices).position(0);

        // ========== 步骤5: 加载和编译 Shader ==========
        // TODO: 使用 ShaderHelper 加载 shader 程序
        // 提示: program = ShaderHelper.buildProgramFromAssets(
        //          context,
        //          "shaders/cube_practice/vertex.glsl",
        //          "shaders/cube_practice/fragment.glsl"
        //       );


        // TODO: 获取 uniform 变量位置
        // 提示: mvpMatrixUniformLocation = GLES32.glGetUniformLocation(program, "u_MVPMatrix");


        // ========== 步骤6: 设置 OpenGL 状态 ==========
        // TODO: 启用深度测试
        // 提示: GLES32.glEnable(GLES32.GL_DEPTH_TEST);


        // TODO: 启用背面剔除
        // 提示: GLES32.glEnable(GLES32.GL_CULL_FACE);
        //       GLES32.glCullFace(GLES32.GL_BACK);


        // TODO: 设置清除颜色（背景色）
        // 提示: GLES32.glClearColor(0.2f, 0.2f, 0.2f, 1.0f);

    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        // 设置视口
        GLES32.glViewport(0, 0, width, height);

        // ========== 步骤7: 创建投影矩阵 ==========
        // TODO: 使用透视投影
        // 提示: float aspect = (float) width / height;
        //       Matrix.perspectiveM(projectionMatrix, 0, 45f, aspect, 0.1f, 100.0f);
        //       参数: 输出矩阵, 偏移, FOV角度, 宽高比, 近裁剪面, 远裁剪面


        // ========== 步骤8: 创建视图矩阵 ==========
        // TODO: 设置相机位置
        // 提示: Matrix.setLookAtM(
        //          viewMatrix, 0,
        //          0f, 0f, 4f,     // 相机位置 (eye)
        //          0f, 0f, 0f,     // 看向的点 (center)
        //          0f, 1f, 0f      // 上方向 (up)
        //       );

    }

    @Override
    public void onDrawFrame(GL10 gl) {
        // 清除颜色和深度缓冲
        GLES32.glClear(GLES32.GL_COLOR_BUFFER_BIT | GLES32.GL_DEPTH_BUFFER_BIT);

        // ========== 步骤9: 更新动画 ==========
        // TODO: 更新旋转角度
        // 提示: angleY += 1.0f;  // 每帧旋转1度
        //       angleX += 0.5f;


        // ========== 步骤10: 创建模型矩阵 ==========
        // TODO: 设置为单位矩阵
        // 提示: Matrix.setIdentityM(modelMatrix, 0);


        // TODO: 应用旋转变换
        // 提示: Matrix.rotateM(modelMatrix, 0, angleX, 1f, 0f, 0f);  // 绕 X 轴
        //       Matrix.rotateM(modelMatrix, 0, angleY, 0f, 1f, 0f);  // 绕 Y 轴


        // ========== 步骤11: 计算 MVP 矩阵 ==========
        // TODO: 矩阵相乘 (注意顺序!)
        // 提示: 先计算 temp = View × Model
        //       Matrix.multiplyMM(tempMatrix, 0, viewMatrix, 0, modelMatrix, 0);
        //       再计算 MVP = Projection × temp
        //       Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, tempMatrix, 0);


        // ========== 步骤12: 使用 Shader 程序 ==========
        // TODO: 激活 shader 程序
        // 提示: GLES32.glUseProgram(program);


        // ========== 步骤13: 传递 MVP 矩阵到 Shader ==========
        // TODO: 设置 uniform 变量
        // 提示: GLES32.glUniformMatrix4fv(mvpMatrixUniformLocation, 1, false, mvpMatrix, 0);


        // ========== 步骤14: 设置顶点属性 ==========
        // TODO: 启用位置属性并设置指针
        // 提示: GLES32.glEnableVertexAttribArray(POSITION_ATTRIBUTE_LOCATION);
        //       GLES32.glVertexAttribPointer(
        //           POSITION_ATTRIBUTE_LOCATION,
        //           COORDS_PER_VERTEX,
        //           GLES32.GL_FLOAT,
        //           false,
        //           0,
        //           vertexBuffer
        //       );


        // TODO: 启用颜色属性并设置指针（方法同上）


        // ========== 步骤15: 绘制立方体 ==========
        // TODO: 使用索引绘制
        // 提示: GLES32.glDrawElements(
        //          GLES32.GL_TRIANGLES,
        //          cubeIndices.length,
        //          GLES32.GL_UNSIGNED_BYTE,
        //          indexBuffer
        //       );


        // ========== 步骤16: 清理 ==========
        // TODO: 禁用顶点属性数组
        // 提示: GLES32.glDisableVertexAttribArray(POSITION_ATTRIBUTE_LOCATION);
        //       GLES32.glDisableVertexAttribArray(COLOR_ATTRIBUTE_LOCATION);

    }
}