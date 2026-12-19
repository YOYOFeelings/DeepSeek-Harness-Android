# 0.2.2-rc.5 rootfs 重建环境记录

- 日期：2026-11-29
- 构建机：Debian 12 (bookworm) x86_64，root
- 工具链：qemu-user-static / debootstrap / xz-utils / patchelf / binutils
- 宿主 Node：v26.13.1，npm 11.20.0（仅用于 npm 解包与沙箱启动测试）
- 快照内 Node：v24.18.0（沿用基线 bionic 二进制，interpreter `/system/bin/linker64`）
- 目标版本：`@deepseek-ai/dsh@0.2.2-rc.5`（registry `latest`，engines `>=24.9.0`）
- 双架构基线：
  - x86_64：本仓 `v0.12.1` `snapshot-x86_64.tar.xz`，sha256 `135046f2…e5ec7`
  - arm64：上游 `kelai141/dsh-mobile-apk v0.10.8` `snapshot-arm64.tar.xz`，sha256 `18648745…d1130`
- npm 安装：`npm install --ignore-scripts @deepseek-ai/dsh@0.2.2-rc.5`，672 packages（含 itself）
- 兼容补丁：`@deepseek-ai/dsh-app-boot/lib/index.js` 的 `internalModules()` 优先走
  `--expose-internals` 下的 `createRequire("internal/modules/*")`，glibc addon 仅作兜底；
  从快照中裁剪 glibc/musl 平台包及跨平台预编译，保留 bionic 版 `node-pty`/`koffi`。
- 沙箱验证：`node --expose-internals usr/lib/node_modules/@deepseek-ai/dsh/lib/bin.js web --port 3129 --no-open`
  输出 `dsh web: http://127.0.0.1:3129/...`，HTTP 401（dsh 自带 token 鉴权）说明端口已监听。
- 热替换验证（沙箱）：`MANIFEST.txt` 两行 sha256/size 与实际快照逐字节一致；`extractTarXz` 静态审阅确认关键文件断言覆盖 `.bionic-compat`；阶段切换/看门狗重启为核心既有链路（未改动）。
- 真机项（Android 15+ linker 回退、FUSE exec 属性、WebView 3080 探活、看门狗重启）均标静态推断，未在本环境实测。

## 发布
- CNB Release：`v0.12.2-dsh-0.2.2-rc.5`（latest）
- 回拉验证：从 Release 下载 `MANIFEST.txt` 与双架构快照，sha256/size 逐项一致。
- PR：`YOYOFeelings/DeepSeek-Harness-Android#4`

## 快照 sha256 对照表

| 架构 | sha256 | size |
|---|---|---|
| x86_64 | `bfc210197989d9b88eb50bc99dd5b768ffe699609fb088a2c4aa8dbccd1e5bb3` | 129606084 |
| arm64 | `b6648518663d053f3e96a7c86dfb38b3e506bf3f4b7cd3445a79f2a3fe9342f3` | 130227468 |

