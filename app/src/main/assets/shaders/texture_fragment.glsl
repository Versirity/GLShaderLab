#version 320 es
// 纹理片段着色器
// 负责从纹理中采样颜色并输出到屏幕

// 设置浮点精度
precision mediump float;

// ========== 输入变量 ==========
// 从顶点着色器接收的插值纹理坐标
// 这个坐标已经被 GPU 自动插值过了
// 每个像素（片段）都会有一个唯一的纹理坐标
in vec2 v_TexCoord;

// ========== Uniform 变量 ==========
// 纹理采样器（Texture Sampler）
// sampler2D 是一个特殊类型，代表 2D 纹理
// 它包含了：
// - 纹理数据（图片）
// - 纹理参数（过滤模式、包裹模式等）
uniform sampler2D u_Texture;

// ========== 输出变量 ==========
// 片段的最终颜色
layout(location = 0) out vec4 fragColor;

void main() {
    // ========== 纹理采样 ==========
    // texture() 函数从纹理中采样（读取）颜色
    //
    // 参数：
    // - u_Texture: 要采样的纹理（sampler2D）
    // - v_TexCoord: 纹理坐标 (u, v)
    //
    // 返回值：
    // - vec4: RGBA 颜色值（每个分量 0.0 到 1.0）
    //
    // texture() 函数的工作原理：
    // 1. 根据纹理坐标 (u, v) 计算要读取的纹理像素（texel）
    // 2. 如果坐标不是整数，会根据过滤模式进行插值
    //    - GL_NEAREST: 选择最近的像素
    //    - GL_LINEAR: 在周围 4 个像素之间线性插值
    // 3. 如果启用了 Mipmap，会自动选择合适的 mipmap 层级
    // 4. 返回采样得到的颜色
    fragColor = texture(u_Texture, v_TexCoord);

    // ========== 其他可能的纹理操作 ==========

    // 示例 1: 调整亮度
    // fragColor = texture(u_Texture, v_TexCoord) * 1.5;

    // 示例 2: 转换为灰度
    // vec4 texColor = texture(u_Texture, v_TexCoord);
    // float gray = dot(texColor.rgb, vec3(0.299, 0.587, 0.114));
    // fragColor = vec4(vec3(gray), texColor.a);

    // 示例 3: 反转颜色
    // vec4 texColor = texture(u_Texture, v_TexCoord);
    // fragColor = vec4(1.0 - texColor.rgb, texColor.a);

    // 示例 4: 混合纹理颜色和固定颜色
    // vec4 texColor = texture(u_Texture, v_TexCoord);
    // vec4 tintColor = vec4(1.0, 0.5, 0.5, 1.0);  // 粉红色调
    // fragColor = texColor * tintColor;

    // 示例 5: 重复纹理坐标（创建平铺效果）
    // vec2 tiledCoord = v_TexCoord * 2.0;  // 重复 2x2 次
    // fragColor = texture(u_Texture, tiledCoord);

    // 在实际应用中，你可以取消注释上面的代码来尝试不同的效果！
}
