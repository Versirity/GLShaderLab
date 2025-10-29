package com.example.glshaderlab.samples.cube;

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
 * 3D 立方体渲染器 (OpenGL ES 3.2)
 * 展示如何使用 MVP (Model-View-Projection) 矩阵进行 3D 渲染
 *
 * MVP 矩阵变换流程：
 * 1. Model 矩阵：将物体从本地空间变换到世界空间
 *    - 旋转：让立方体绕 Y 轴和 X 轴旋转
 *
 * 2. View 矩阵：将世界空间变换到相机空间（观察空间）
 *    - 定义相机的位置和朝向
 *    - 使用 Matrix.setLookAtM() 创建
 *
 * 3. Projection 矩阵：将相机空间变换到裁剪空间
 *    - 透视投影：近大远小，符合人眼观察
 *    - 使用 Matrix.perspectiveM() 创建
 *
 * 最终变换：gl_Position = Projection * View * Model * position
 */
public class CubeRenderer implements GLSurfaceView.Renderer {

    private final Context context;

    // ========== 立方体顶点数据 ==========
    // 立方体有 8 个顶点，每个顶点有 3 个坐标 (X, Y, Z)
    // 使用 1.0 的边长，中心在原点
    private final float[] cubeVertices = {
            // 前面 4 个顶点 (Z = 0.5)
            -0.5f,  0.5f,  0.5f,  // 0: 左上前
             0.5f,  0.5f,  0.5f,  // 1: 右上前
            -0.5f, -0.5f,  0.5f,  // 2: 左下前
             0.5f, -0.5f,  0.5f,  // 3: 右下前

            // 后面 4 个顶点 (Z = -0.5)
            -0.5f,  0.5f, -0.5f,  // 4: 左上后
             0.5f,  0.5f, -0.5f,  // 5: 右上后
            -0.5f, -0.5f, -0.5f,  // 6: 左下后
             0.5f, -0.5f, -0.5f   // 7: 右下后
    };

    // 每个顶点的颜色 (RGBA)
    // 8 个顶点，每个顶点 4 个颜色分量
    private final float[] cubeColors = {
            // 前面 4 个顶点的颜色
            1.0f, 0.0f, 0.0f, 1.0f,  // 0: 红色
            0.0f, 1.0f, 0.0f, 1.0f,  // 1: 绿色
            0.0f, 0.0f, 1.0f, 1.0f,  // 2: 蓝色
            1.0f, 1.0f, 0.0f, 1.0f,  // 3: 黄色

            // 后面 4 个顶点的颜色
            1.0f, 0.0f, 1.0f, 1.0f,  // 4: 品红色
            0.0f, 1.0f, 1.0f, 1.0f,  // 5: 青色
            1.0f, 1.0f, 1.0f, 1.0f,  // 6: 白色
            0.5f, 0.5f, 0.5f, 1.0f   // 7: 灰色
    };

    // 索引数组：定义立方体的 6 个面
    // 每个面由 2 个三角形组成，每个三角形 3 个顶点
    // 总共 6 * 2 * 3 = 36 个索引
    private final byte[] cubeIndices = {
            // 前面 (逆时针)
            0, 2, 1,  1, 2, 3,
            // 右面
            1, 3, 5,  5, 3, 7,
            // 后面
            5, 7, 4,  4, 7, 6,
            // 左面
            4, 6, 0,  0, 6, 2,
            // 上面
            4, 0, 5,  5, 0, 1,
            // 下面
            2, 6, 3,  3, 6, 7
    };

    // OpenGL 缓冲区
    private FloatBuffer vertexBuffer;
    private FloatBuffer colorBuffer;
    private ByteBuffer indexBuffer;

    // OpenGL 程序句柄
    private int program;

    // 着色器属性和 Uniform 位置
    private static final int POSITION_ATTRIBUTE_LOCATION = 0;
    private static final int COLOR_ATTRIBUTE_LOCATION = 1;
    private int mvpMatrixUniformLocation;  // MVP 矩阵的 uniform 位置

    // ========== MVP 矩阵 ==========
    // 矩阵在 OpenGL 中是 16 个 float 的数组（4x4 矩阵）
    private final float[] modelMatrix = new float[16];       // 模型矩阵
    private final float[] viewMatrix = new float[16];        // 视图矩阵
    private final float[] projectionMatrix = new float[16];  // 投影矩阵
    private final float[] mvpMatrix = new float[16];         // 最终的 MVP 矩阵

    // 旋转角度（用于动画）
    private float angleY = 0.0f;  // 绕 Y 轴的旋转角度
    private float angleX = 0.0f;  // 绕 X 轴的旋转角度

    // 常量
    private static final int COORDS_PER_VERTEX = 3;
    private static final int COLORS_PER_VERTEX = 4;

    /**
     * 构造函数
     */
    public CubeRenderer(Context context) {
        this.context = context;

        // 初始化顶点缓冲区
        vertexBuffer = ByteBuffer.allocateDirect(cubeVertices.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        vertexBuffer.put(cubeVertices);
        vertexBuffer.position(0);

        // 初始化颜色缓冲区
        colorBuffer = ByteBuffer.allocateDirect(cubeColors.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        colorBuffer.put(cubeColors);
        colorBuffer.position(0);

        // 初始化索引缓冲区（使用 byte 类型）
        indexBuffer = ByteBuffer.allocateDirect(cubeIndices.length)
                .order(ByteOrder.nativeOrder());
        indexBuffer.put(cubeIndices);
        indexBuffer.position(0);
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        // 设置清屏颜色为深灰色
        GLES32.glClearColor(0.2f, 0.2f, 0.2f, 1.0f);

        // 启用深度测试
        // 深度测试确保近处的物体会遮挡远处的物体
        // 这对于正确渲染 3D 场景至关重要
        GLES32.glEnable(GLES32.GL_DEPTH_TEST);

        // 启用背面剔除
        // 只渲染面向相机的面，提高性能
        GLES32.glEnable(GLES32.GL_CULL_FACE);
        GLES32.glCullFace(GLES32.GL_BACK);

        // 加载并编译着色器程序
        program = ShaderHelper.buildProgramFromAssets(
                context,
                "shaders/cube/vertex.glsl",
                "shaders/cube/fragment.glsl"
        );

        // 获取 MVP 矩阵的 uniform 位置
        // uniform 变量是从 CPU 传递给 GPU 的全局变量
        mvpMatrixUniformLocation = GLES32.glGetUniformLocation(program, "u_MVPMatrix");

        // ========== 初始化 View 矩阵 ==========
        // View 矩阵定义相机的位置和朝向
        // setLookAtM 参数：
        // - 眼睛位置 (eyeX, eyeY, eyeZ): 相机在哪里
        // - 观察点 (centerX, centerY, centerZ): 相机看向哪里
        // - 上方向 (upX, upY, upZ): 相机的"上"是哪个方向
        Matrix.setLookAtM(
                viewMatrix, 0,     // 输出矩阵和偏移
                0f, 0f, 4f,        // 相机位置：在 Z 轴正方向 4 个单位处
                0f, 0f, 0f,        // 观察点：看向原点
                0f, 1f, 0f         // 上方向：Y 轴正方向
        );
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        // 设置视口大小
        GLES32.glViewport(0, 0, width, height);

        // ========== 创建 Projection 矩阵 ==========
        // 透视投影矩阵：创建"近大远小"的透视效果
        // 参数说明：
        // - 视野角度 (fovy): 45 度，决定视野的宽广程度
        // - 宽高比 (aspect): 屏幕宽度/高度
        // - 近裁剪面 (near): 0.1，小于这个距离的物体不会被渲染
        // - 远裁剪面 (far): 100.0，大于这个距离的物体不会被渲染
        float aspect = (float) width / height;
        Matrix.perspectiveM(
                projectionMatrix, 0,  // 输出矩阵和偏移
                45f,                  // 视野角度（FOV）
                aspect,               // 宽高比
                0.1f,                 // 近裁剪面
                100.0f                // 远裁剪面
        );
    }
    private float traslateY=0;
    private float traslateX=0;
    private float time=0;

    @Override
    public void onDrawFrame(GL10 gl) {
        // 1. 清空颜色缓冲区和深度缓冲区
        // 深度缓冲区记录每个像素的深度信息，用于深度测试
        GLES32.glClear(GLES32.GL_COLOR_BUFFER_BIT | GLES32.GL_DEPTH_BUFFER_BIT);

        // 2. 更新旋转角度（创建动画效果）
        angleY += 1.0f;  // 每帧旋转 1 度
        angleX += 0.5f;  // 每帧旋转 0.5 度

        // 3. ========== 创建 Model 矩阵 ==========
        // Model 矩阵将物体从本地空间变换到世界空间
        // 变换顺序很重要：先旋转，再平移（如果需要）

        // 3.1 初始化为单位矩阵（不做任何变换）
        Matrix.setIdentityM(modelMatrix, 0);

        // 3.2 绕 Y 轴旋转（水平旋转）
        // rotateM 参数：矩阵、偏移、角度、旋转轴 (x, y, z)
        //
        //// 3.3 绕 X 轴旋转（垂直旋转）

        time += 0.02f;  // 控制运动速度
        float translateX = (float) (Math.sin(time) * 3.0);
        float translateY = (float) (Math.cos(time) * 1.0);  // Y 轴也可以动起来
        //if(traslateY<3){
        //    traslateY-=0.4f;
        //}else {
        //    traslateY+=0.4f;
        //}
        Matrix.translateM(modelMatrix,0,translateX,translateY,0f);
        //Matrix.translateM(modelMatrix,0,0f,traslateY,0f);
        Matrix.rotateM(modelMatrix, 0, angleX, 1f, 0f, 0f);
        Matrix.rotateM(modelMatrix, 0, angleY, 0f, 1f, 0f);

        // 4. ========== 计算最终的 MVP 矩阵 ==========
        // MVP = Projection * View * Model
        // 先计算 View * Model
        float[] tempMatrix = new float[16];
        Matrix.multiplyMM(tempMatrix, 0, viewMatrix, 0, modelMatrix, 0);

        // 再计算 Projection * (View * Model)
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, tempMatrix, 0);

        // 5. 使用着色器程序
        GLES32.glUseProgram(program);

        // 6. 将 MVP 矩阵传递给着色器
        // glUniformMatrix4fv: 传递 4x4 矩阵
        // 参数：uniform 位置、矩阵数量、是否转置、矩阵数据、偏移
        GLES32.glUniformMatrix4fv(mvpMatrixUniformLocation, 1, false, mvpMatrix, 0);

        // 7. 设置顶点位置属性
        GLES32.glEnableVertexAttribArray(POSITION_ATTRIBUTE_LOCATION);
        GLES32.glVertexAttribPointer(
                POSITION_ATTRIBUTE_LOCATION,
                COORDS_PER_VERTEX,
                GLES32.GL_FLOAT,
                false,
                0,
                vertexBuffer
        );

        // 8. 设置顶点颜色属性
        GLES32.glEnableVertexAttribArray(COLOR_ATTRIBUTE_LOCATION);
        GLES32.glVertexAttribPointer(
                COLOR_ATTRIBUTE_LOCATION,
                COLORS_PER_VERTEX,
                GLES32.GL_FLOAT,
                false,
                0,
                colorBuffer
        );

        // 9. 使用索引绘制立方体
        // glDrawElements: 使用索引数组绘制
        // 参数：图元类型、索引数量、索引类型、索引缓冲区
        GLES32.glDrawElements(
                GLES32.GL_TRIANGLES,           // 绘制三角形
                cubeIndices.length,            // 36 个索引
                GLES32.GL_UNSIGNED_BYTE,       // 索引类型为 byte
                indexBuffer                     // 索引缓冲区
        );

        // 10. 禁用顶点属性数组
        GLES32.glDisableVertexAttribArray(POSITION_ATTRIBUTE_LOCATION);
        GLES32.glDisableVertexAttribArray(COLOR_ATTRIBUTE_LOCATION);
    }
}
