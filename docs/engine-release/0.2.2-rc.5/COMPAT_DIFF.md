# DSH 0.1.0-rc.6 → 0.2.2-rc.5 兼容性核对（前后 diff）

## 启动参数
- `EngineProcess.kt` 仍写死：`node --expose-internals <dsh>/lib/bin.js web --port 3080`
- 0.2.2-rc.5 实测（宿主 Node 24/26）：`web --port <n>` 正常解析并监听（输出 `dsh web: http://127.0.0.1:<n>/...`）。
- 新增 `--no-open` 可抑制自动开浏览器；App 必须传该参数，否则调用系统 `open` 在 Android 静默失败（已确认）。
- 0.2.x 新增 token 鉴权：无 `?token=` 访问返回 401；App 从启动输出解析 token 并带 token 加载页面，探活改判 HTTP 非 401，且探活 GET 也带 `?token=`（token 为空退回裸 `/` 兼容 0.1.x）。
- WebView 加载按引擎版本分支（`EngineProcess.isInstalledDsh02x`）：0.2.x 等 token 带 `?token=` 加载；0.1.x stdout 无 token 行，直接裸地址 `loadUrl`，不再 10s 空等后只显示重试。
- 结论：Kotlin 侧已加 `--no-open`、token 解析与按版本加载，命令行兼容，旧 0.1.x 快照继续可用。

## 环境变量
- `DSH_HOME`/`HOME`/`TMPDIR` 约定未变：`@deepseek-ai/dsh-home-paths` 仍读 `DSH_HOME`，缺省 `~/.dsh`；`TMPDIR` 沿用基础 rootfs。
- 结论：无需改 `EngineProcess.kt` env 注入。

## 依赖与关键文件
- Node 24.18.0 的 DT_NEEDED 与 `RuntimePermissions.NODE_NEEDED_LIBS` 8 项一致（z/cares/sqlite3/crypto.3/ssl.3/icu x2/c++_shared），清单无需改。
- 新版 glibc 预编译 native addon（`node-addon-require-builtin-linux-{x64,arm64}-gnu`、`node-addon-system`、`sharp`、`koffi`、`node-pty`、`sherpa-onnx` 等）已从快照裁剪；bionic 版 `node-pty`/`koffi` 从基线保留。
- `dsh-app-boot` 包补丁：`internalModules()` 优先 `createRequire("internal/modules/*")`，addon 作兜底；补丁 diff 见 `dsh-app-boot.patch`。
- 为避免未打补丁的 0.2.x 包被安装，快照内放 `.bionic-compat` 标记；`verifyCriticalFiles`/`extractTarXz` 已加断言。

## 前后 diff 归档
- `dsh-app-boot-index.orig.js` / `dsh-app-boot-index.patched.js` / `dsh-app-boot.patch`
- 本文件 + `ENVIRONMENT.md`
