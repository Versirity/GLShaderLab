#version 320 es
// 3D 立方体顶点着色器
// 展示 MVP (Model-View-Projection) 矩阵的使用

// ========== 输入属性 ==========
// 顶点位置（在模型的本地空间中）
layout(location = 0) in vec4 a_Position;

// 顶点颜色
layout(location = 1) in vec4 a_Color;

// ========== Uniform 变量 ==========
// MVP 矩阵：将顶点从模型空间变换到裁剪空间
// uniform 变量在整个绘制调用中保持不变，对所有顶点都相同
// mat4 是 4x4 矩阵类型
uniform mat4 u_MVPMatrix;

// ========== 输出变量 ==========
// 将颜色传递给片段着色器
// 会在顶点之间自动进行插值
out vec4 v_Color;

void main() {
    // 将顶点颜色传递给片段着色器
    v_Color = a_Color;

    // ========== MVP 变换 ==========
    // 将顶点位置从模型空间变换到裁剪空间
    //
    // 变换流程：
    // 1. a_Position: 模型空间坐标（立方体的本地坐标）
    // 2. Model 变换: 旋转、平移、缩放 -> 世界空间坐标
    // 3. View 变换: 相机变换 -> 观察空间坐标（相机空间）
    // 4. Projection 变换: 透视投影 -> 裁剪空间坐标
    //
    // u_MVPMatrix = Projection * View * Model
    // gl_Position = u_MVPMatrix * a_Position
    //
    // OpenGL 会自动进行：
    // 5. 透视除法: 除以 w 分量 -> 标准化设备坐标 (NDC)
    // 6. 视口变换: NDC -> 屏幕坐标
    gl_Position = u_MVPMatrix * a_Position;
}
