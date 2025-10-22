// 片段着色器
// 负责处理每个像素（片段）的颜色

// 设置浮点精度为中等精度
// lowp: 低精度 (-2^8 到 2^8)
// mediump: 中等精度 (-2^14 到 2^14) - 适合大多数颜色计算
// highp: 高精度 (-2^62 到 2^62) - 用于位置计算
precision mediump float;

// 从顶点着色器接收的插值颜色
// OpenGL 会自动在三个顶点之间进行线性插值
// 例如：红色顶点和蓝色顶点之间的像素会是紫色
varying vec4 v_Color;

void main() {
    // gl_FragColor 是内置变量，表示片段（像素）的最终颜色
    // 直接使用从顶点着色器传来的插值颜色
    gl_FragColor = v_Color;
}
