#version 320 es
// 场景顶点着色器
// 展示 UBO (Uniform Buffer Object) 的使用

// ========== 输入属性 ==========
layout(location = 0) in vec3 a_Position;
layout(location = 1) in vec4 a_Color;

// ========== UBO (Uniform Buffer Object) ==========
// uniform block: 将多个 uniform 组织在一起
// 优势：
// 1. 可在多个着色器程序间共享
// 2. 减少 uniform 更新次数
// 3. 更高效的内存布局
//
// layout(std140): 标准布局规则
// - 确保 C++ 和 GLSL 的内存布局一致
// - 每个成员按特定规则对齐
//
// binding = 0: 绑定点
// - 在 CPU 端使用 glBindBufferBase 绑定到相同的绑定点
// - 或使用 glUniformBlockBinding 设置绑定点
layout(std140, binding = 0) uniform Matrices {
    mat4 u_MVP;  // Model-View-Projection 矩阵
};

// ========== 输出变量 ==========
out vec4 v_Color;

void main() {
    // 使用 UBO 中的 MVP 矩阵变换顶点
    gl_Position = u_MVP * vec4(a_Position, 1.0);

    // 传递颜色到片段着色器
    v_Color = a_Color;
}
