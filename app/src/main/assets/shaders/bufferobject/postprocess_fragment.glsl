#version 320 es
// 后处理片段着色器
// 对 FBO 渲染的纹理应用后处理效果

precision mediump float;

// ========== 输入变量 ==========
in vec2 v_TexCoord;

// ========== Uniform 变量 ==========
// FBO 渲染的纹理
uniform sampler2D u_Texture;

// ========== 输出变量 ==========
layout(location = 0) out vec4 fragColor;

void main() {
    // 从纹理采样原始颜色
    vec4 color = texture(u_Texture, v_TexCoord);

    // ========== 后处理效果 ==========

    // 效果 0: 无后处理（显示原始颜色）- 默认启用
    fragColor = color;

    // 效果 1: 灰度化（取消注释启用）
    // 使用 Luma 标准转换公式
    // float gray = dot(color.rgb, vec3(0.299, 0.587, 0.114));
    // fragColor = vec4(vec3(gray), color.a);

    // 效果 2: 反转颜色（取消注释启用）
    // fragColor = vec4(1.0 - color.rgb, color.a);

    // 效果 3: 边缘检测（Sobel 算子）
    // 取消注释启用
    /*
    vec2 texelSize = 1.0 / vec2(textureSize(u_Texture, 0));

    // Sobel 核
    float sobelX[9] = float[](
        -1.0, 0.0, 1.0,
        -2.0, 0.0, 2.0,
        -1.0, 0.0, 1.0
    );
    float sobelY[9] = float[](
        -1.0, -2.0, -1.0,
         0.0,  0.0,  0.0,
         1.0,  2.0,  1.0
    );

    float gx = 0.0;
    float gy = 0.0;

    for (int i = -1; i <= 1; i++) {
        for (int j = -1; j <= 1; j++) {
            vec2 offset = vec2(float(i), float(j)) * texelSize;
            vec4 sample = texture(u_Texture, v_TexCoord + offset);
            float luminance = dot(sample.rgb, vec3(0.299, 0.587, 0.114));

            int index = (i + 1) * 3 + (j + 1);
            gx += luminance * sobelX[index];
            gy += luminance * sobelY[index];
        }
    }

    float edge = sqrt(gx * gx + gy * gy);
    fragColor = vec4(vec3(edge), 1.0);
    */

    // 效果 4: 模糊（简单 3x3 盒式模糊）
    // 取消注释启用
    /*
    vec2 texelSize = 1.0 / vec2(textureSize(u_Texture, 0));
    vec3 result = vec3(0.0);

    for (int x = -1; x <= 1; x++) {
        for (int y = -1; y <= 1; y++) {
            vec2 offset = vec2(float(x), float(y)) * texelSize;
            result += texture(u_Texture, v_TexCoord + offset).rgb;
        }
    }

    result /= 9.0;  // 平均 9 个采样点
    fragColor = vec4(result, 1.0);
    */

    // 效果 5: 色调分离（Posterization）
    // 取消注释启用
    /*
    float levels = 8.0;  // 颜色级别
    vec3 posterized = floor(color.rgb * levels) / levels;
    fragColor = vec4(posterized, color.a);
    */

    // 提示：你可以尝试组合多个效果，或创建自己的后处理效果！
}
