#version 320 es
// 后处理顶点着色器
// 用于渲染全屏四边形，显示 FBO 纹理

// ========== 输入属性 ==========
// 屏幕空间位置（-1 到 1）
layout(location = 0) in vec2 a_Position;

// 纹理坐标
layout(location = 1) in vec2 a_TexCoord;

// ========== 输出变量 ==========
out vec2 v_TexCoord;

void main() {
    // 直接使用屏幕空间位置（不需要变换）
    gl_Position = vec4(a_Position, 0.0, 1.0);

    // 传递纹理坐标
    v_TexCoord = a_TexCoord;
}
