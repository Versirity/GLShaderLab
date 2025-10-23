#version 320 es
// 指定 GLSL 版本为 3.20 ES（OpenGL ES 3.2）

// 片段着色器
// 负责处理每个像素（片段）的颜色

// 设置浮点精度为中等精度
// lowp: 低精度 (-2^8 到 2^8) - 适合简单颜色
// mediump: 中等精度 (-2^14 到 2^14) - 适合大多数颜色计算
// highp: 高精度 (-2^62 到 2^62) - 用于精确计算
precision mediump float;

// 从顶点着色器接收的插值颜色（输入）
// in 替代了旧版本的 varying 关键字（OpenGL ES 3.0+）
// OpenGL 会自动在三个顶点之间进行线性插值
// 例如：红色顶点和蓝色顶点之间的像素会是紫色
in vec4 v_Color;

// 输出颜色
// OpenGL ES 3.0+ 不再使用 gl_FragColor，而是使用自定义输出变量
// layout(location = 0) 指定输出到第一个颜色附件（通常是屏幕）
layout(location = 0) out vec4 fragColor;

void main() {
    // 将从顶点着色器传来的插值颜色输出
    fragColor = v_Color;
}
