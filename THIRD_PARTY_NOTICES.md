# 第三方组件许可声明

EmoteLib 的原创代码依据根目录 [LICENSE](LICENSE) 中的 MIT License 授权。下列第三方组件不纳入该许可范围，其权利归原权利人所有，并分别适用下列条款。

本声明涵盖仓库中包含或随安装包分发的第三方组件，不适用于仅用于构建的 Gradle 插件与工具。

## GIF 编码器

涉及文件：

- `app/src/main/java/com/lorem/picker/AnimatedGifEncoder.java`，内含 `NeuQuant`、`LZWEncoder` 及像素量化、LZW 编码相关实现。
- `GifEncoder_src.java`，为仓库根目录保留的源码文件，不参与当前 Android 应用构建。

EmoteLib 在上述源码的基础上进行了 Android `Bitmap` 适配及透明通道相关修改。

上游许可声明参考：<https://android.googlesource.com/platform/external/glide/+/android-8.1.0_r33/third_party/gif_encoder/LICENSE>

### AnimatedGifEncoder 与 LZWEncoder

上游许可声明原文：

> No copyright asserted on the source code of this class. May be used for any purpose, however, refer to the Unisys LZW patent for restrictions on use of the associated LZWEncoder class. Please forward any corrections to kweiner@fmsware.com.

### NeuQuant

`AnimatedGifEncoder.java` 内嵌的 `NeuQuant` 实现保留了如下原始声明：

> NeuQuant Neural-Net Quantization Algorithm
>
> Copyright (c) 1994 Anthony Dekker
>
> NEUQUANT Neural-Net quantization algorithm by Anthony Dekker, 1994. See "Kohonen neural networks for optimal colour quantization" in "Network: Computation in Neural Systems" Vol. 5 (1994) pp 351-367. for a discussion of the algorithm.
>
> Any party obtaining a copy of these files from the author, directly or indirectly, is granted, free of charge, a full and unrestricted irrevocable, world-wide, paid up, royalty-free, nonexclusive right and license to deal in this software and documentation files (the "Software"), including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons who receive copies from any such party to do so, with the only requirement being that this copyright notice remain intact.

## Shizuku API

涉及依赖（版本 13.1.5）：

- `dev.rikka.shizuku:api`
- `dev.rikka.shizuku:provider`
- `dev.rikka.shizuku:aidl`
- `dev.rikka.shizuku:shared`（传递依赖）

来源：<https://github.com/RikkaApps/Shizuku-API>

许可：MIT License

Copyright (c) 2021 RikkaW

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
