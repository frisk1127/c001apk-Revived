<div align="center">

<img src="docs/assets/c001apk-revived-rounded.png" width="128" alt="c001apk-Revived 图标">

<h1>c001apk-Revived</h1>

<p>基于 Jetpack Compose 的酷安第三方客户端</p>

<p>
  <a href="https://github.com/frisk1127/c001apk-Revived/stargazers"><img src="https://img.shields.io/github/stars/frisk1127/c001apk-Revived?style=flat&amp;logo=github&amp;label=Stars&amp;color=e3b341" alt="GitHub Stars"></a>
  <a href="https://github.com/frisk1127/c001apk-Revived/releases"><img src="https://img.shields.io/github/downloads/frisk1127/c001apk-Revived/total?label=Downloads&amp;color=2da44e" alt="累计下载量"></a>
  <a href="https://github.com/frisk1127/c001apk-Revived/releases"><img src="https://img.shields.io/github/v/release/frisk1127/c001apk-Revived?include_prereleases&amp;sort=date&amp;label=Release&amp;color=4f8cc9" alt="最新版本（含预发布版）"></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&amp;logoColor=white" alt="Android 7.0+">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-AGPL--3.0-blue" alt="AGPL-3.0"></a>
</p>

<p>
  <a href="https://github.com/frisk1127/c001apk-Revived/releases">下载应用</a> ·
  <a href="https://t.me/c001apk_revived">Telegram 频道</a> ·
  <a href="https://t.me/c001apk_Revived_CI">CI 频道</a> ·
  <a href="CHANGELOG.md">更新日志</a> ·
  <a href="https://github.com/frisk1127/c001apk-Revived/issues">问题反馈</a>
</p>

</div>

在 [c001apk-compose](https://github.com/bggRGjQaUbCoE/c001apk-compose) 的基础上继续维护，提供 MD3E（Material 3 Expressive）与 miuix（支持 OS4 / OS3 风格切换）双套界面，支持多账号切换、自定义底栏、动态浏览、图文发布、评论回复、消息与私信，以及实况图片、HDR 显示、产品参数对比和收藏备份。

## 界面预览

miuix 深色模式，点击图片可查看原图。

<table>
  <tr>
    <th align="center">首页</th>
    <th align="center">动态与评论</th>
    <th align="center">主题设置</th>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="docs/assets/screenshots/miuix-home.jpg"><img src="docs/assets/screenshots/miuix-home.jpg" width="260" alt="miuix OS4 首页：渐进模糊顶栏、胶囊标签与自定义悬浮底栏"></a></td>
    <td align="center" width="33%"><a href="docs/assets/screenshots/miuix-feed.jpg"><img src="docs/assets/screenshots/miuix-feed.jpg" width="260" alt="miuix OS4 动态与评论：渐进模糊顶栏、胶囊排序与楼中楼回复"></a></td>
    <td align="center" width="33%"><a href="docs/assets/screenshots/miuix-theme.jpg"><img src="docs/assets/screenshots/miuix-theme.jpg" width="260" alt="miuix OS4 主题设置：深浅预览、动态取色与 OS4/OS3 风格切换"></a></td>
  </tr>
</table>

<details>
<summary>更多预览（MD3E 与平板／横屏双栏）</summary>

#### Material 3 Expressive（MD3E）

<table>
  <tr>
    <th align="center">首页</th>
    <th align="center">动态与评论</th>
    <th align="center">主题设置</th>
  </tr>
  <tr>
    <td align="center" width="33%"><a href="docs/assets/screenshots/md3e-home.jpg"><img src="docs/assets/screenshots/md3e-home.jpg" width="260" alt="MD3E 首页：标签指示条、卡片层级与自定义底栏"></a></td>
    <td align="center" width="33%"><a href="docs/assets/screenshots/md3e-feed.jpg"><img src="docs/assets/screenshots/md3e-feed.jpg" width="260" alt="MD3E 动态与评论：圆形返回按钮与分段排序栏"></a></td>
    <td align="center" width="33%"><a href="docs/assets/screenshots/md3e-theme.jpg"><img src="docs/assets/screenshots/md3e-theme.jpg" width="260" alt="MD3E 主题设置：预览框、调色板与分段设置卡片"></a></td>
  </tr>
</table>

#### 平板与横屏双栏

<table>
  <tr>
    <th align="center">miuix OS4 双栏</th>
    <th align="center">MD3E 双栏</th>
  </tr>
  <tr>
    <td align="center" width="50%"><a href="docs/assets/screenshots/tablet-miuix.jpg"><img src="docs/assets/screenshots/tablet-miuix.jpg" width="400" alt="miuix OS4 平板双栏：收起态顶栏胶囊导航与左右分栏"></a></td>
    <td align="center" width="50%"><a href="docs/assets/screenshots/tablet-md3e.jpg"><img src="docs/assets/screenshots/tablet-md3e.jpg" width="400" alt="MD3E 平板双栏：WideNavigationRail 侧边栏与左右分栏"></a></td>
  </tr>
</table>

</details>

## 功能

- **双界面** — MD3E（Material 3 Expressive）与 miuix 可即时切换，无需重启。miuix 支持 OS4 液态玻璃（悬浮底栏、胶囊菜单、渐进模糊）与 OS3 经典风格切换；两套界面统一采用预测性返回过渡，Android 14 及以上可在主题设置中随时开关。
- **背景模糊** — miuix 支持开启高级材质模糊，可选择全局（包含弹窗）或仅模糊顶栏、底栏与标签栏，覆盖首页、应用、话题、搜索、评论排序与个人主页。
- **自定义底栏与“我的”** — 拆分独立消息通知页，“我的”页整合账号概览、常用功能与设置入口；支持在首页与“我的”之间自由固定最多 3 个常用入口（消息、本地收藏、云端收藏、历史记录、设置）并拖拽排序。
- **账号管理** — 支持添加、切换、移除账号；提供账号密码与网页登录。登录成功后自动尝试获取数字联盟 ID（szlmid）并提示结果，后续可手动刷新或填写。
- **实况与 HDR 图片** — 支持实况图片播放、声音开关、重播与默认保存为实况（Motion Photo V2 封装，兼容 HyperOS 相册与 MT 管理器），以及 Ultra HDR 图片显示。
- **图片浏览** — 全屏圆角过渡、手势缩放、滑动切换、后台批量保存与原始 GIF 保存，内置本地图片与实况缓存上限管理。
- **产品参数** — 原生参数页面，支持同机型不同配置和跨机型对比，最多同时比较 10 组配置。
- **原生众测** — 在应用内查看众测详情、活动规则和报名须知，并进入报名页面。
- **横屏、平板与分屏适配** — 自定义首页板块显示与拖拽排序，支持一键回顶；横屏、平板及分屏场景自动切换为侧边导航栏（miuix OS4 `GlassNavigationRail` 支持展开／收起并融入顶栏，MD3E 使用 `WideNavigationRail`），打开动态自动进入左右双栏浏览，并针对宽屏优化了设置页、主题预览与挖孔安全区布局。
- **发布与回复** — 支持选择 `@` 用户、`#` 话题和系统相册图片，评论中展示回复对象头像与回复关系；支持 30 个牛牛表情的显示及发送。
- **收藏与备份** — 本地收藏支持搜索、图片预览和 JSON 备份导入导出；云端收藏按收藏夹管理，收藏动态时可多选或新建收藏夹，支持跨收藏夹搜索动态及长文章正文、显示命中片段，长按自己的收藏夹可确认删除。
- **动态文档导出** — 动态详情页顶部提供独立的“导出为…”按钮，可保存为 Markdown 或 HTML。
- **搜索与跳转** — 站内搜索与搜索历史，支持通过酷安帖子链接和搜索链接直接打开对应页面。
- **主题与触感** — 支持动态取色、色彩风格（PaletteStyle）、色彩标准（ColorSpec）、深浅主题预览、纯黑背景、字号与界面缩放；可切换 Revived／原版图标；触觉反馈支持开关、调节强度及拖动反馈。

> 背景模糊需要 Android 13 及以上；Ultra HDR 与动态预测性返回开关需要 Android 14 及以上；实况播放需要图片附带视频数据。

## 下载

前往 [Releases](https://github.com/frisk1127/c001apk-Revived/releases) 或关注 [Telegram 更新频道](https://t.me/c001apk_revived) 获取正式版，支持 **Android 7.0 及以上**；每次提交的 CI 测试构建会自动推送至 [Telegram CI 频道](https://t.me/c001apk_Revived_CI)。各版本变化见 [更新日志](CHANGELOG.md)。

从旧版 c001apk-compose 升级时，同签名且版本号不低于已安装版本的安装包可直接覆盖安装，保留原有数据。收藏备份入口位于 **我的 → 本地收藏 → 右上角菜单**。

## 常用入口

| 功能 | 入口 |
| --- | --- |
| 切换 MD3E／miuix | 我的 → 主题设置 → 界面风格 |
| 切换 miuix OS4／OS3 与模糊 | miuix：我的 → 主题设置 → Miuix 风格 / 模糊 |
| 自定义底栏布局 | 我的 → 导航栏布局 |
| 预测性返回开关 | 我的 → 主题设置 → 预测性返回（Android 14+） |
| 添加或切换账号 | 我的 → 顶部账号卡片右侧的账号管理按钮 |
| 手动刷新数字联盟 ID | 设置 → 数字联盟 ID → 自动获取并保存 |
| 收藏备份 | 我的 → 本地收藏 → 右上角菜单 |
| 问题反馈 | 设置 → 关于 → 反馈 |

## 开发

使用 Kotlin 和 Jetpack Compose，`main` 为主线。版本号由 Git 提交记录生成，本地构建请保留完整 Git 历史。

任意分支的每次代码提交都会触发 [CI](https://github.com/frisk1127/c001apk-Revived/actions/workflows/ci.yml) 自动运行单元测试、构建签名 Release APK，并将产物与提交信息推送至 [c001apk Revived CI](https://t.me/c001apk_Revived_CI)（纯文档改动跳过自动构建，也可手动触发）。

<details>
<summary>本地构建</summary>

需要 JDK 21、Android SDK 37.2 和 Build Tools 36.0.0。在项目根目录执行：

```powershell
.\gradlew assembleDebug
.\gradlew assembleRelease
.\gradlew :app:testDebugUnitTest :media-support:testDebugUnitTest
```

APK 输出至 `app/build/outputs/apk/` 对应目录。签名信息通过不纳入 Git 的 `local.properties` 配置。

Release 默认开启 R8，排查混淆问题时可使用 `assembleRelease -PdisableR8=true` 构建。

</details>

## 致谢与许可

感谢 [c001apk-compose](https://github.com/bggRGjQaUbCoE/c001apk-compose)、[Miuix](https://github.com/compose-miuix-ui/miuix) 及各项目贡献者。第三方组件及许可信息可在应用的开源许可证页面和 [第三方声明](THIRD_PARTY_NOTICES.md) 中查看。

感谢 [LINUX DO](https://linux.do/) 社区为开源项目提供交流与展示的空间。

本项目采用 [AGPL-3.0](LICENSE) 许可证。
