# 怎么让别人的服务器帮我编译（不用装任何东西）

这台电脑上 Forge 的编译工具坏了（见 README 排错记录：连空工程都编不过）。
下面这条路**不需要在这台电脑上编译**，用 GitHub 的免费服务器跑，报错也能看到。

---

## 先看这张表：GitHub 界面上的英文对照

照着找按钮用，不用看懂英文。

| 界面上的英文 | 中文界面显示为 | 意思 |
|---|---|---|
| Sign up | 注册 | 注册账号 |
| Sign in / Log in | 登录 | 登录 |
| New repository | 新建存储库 | 新建项目 |
| Repository name | 存储库名称 | 项目名字（随便起） |
| Public | 公开 | 免费不限额 |
| Private | 私有 | 免费额度少 |
| Create repository | 创建存储库 | 创建项目 |
| uploading an existing file | 上传现有文件 | 上传已有文件 |
| Choose your files | 选择文件 | 选择文件 |
| Commit changes | 提交更改 | 确认上传 |
| Actions | 操作 / Actions | 自动构建（仓库顶部标签栏） |
| Artifacts | 工件 / 产出物 | 编译好的文件在这下载 |
| Build | 构建 | 日志里的一个步骤名 |
| Code | 代码 | 代码页 |

> 「仓库」「存储库」「代码库」都是同一个东西，指的是你放代码的那个项目。

---

## 第一步：注册账号

1. 打开 <https://github.com>
2. 点右上角 **注册（Sign up）**
3. 填：邮箱、密码、用户名（英文或数字，不要中文）
4. 收邮件，点邮件里的验证链接
5. 免费，不用绑卡

## 第二步：新建仓库

1. 登录后，点右上角 **`+`** 号
2. 选 **新建仓库（New repository）**
3. 仓库名字填：`starlight-arcana`
4. 选 **公开（Public）**
5. 下面的"初始化"选项（README、.gitignore、许可证）**一个都别勾**
6. 点最下面的 **创建仓库（Create repository）**

## 第三步：上传文件

1. 在刚建好的仓库页面，中间有一段提示，点其中的
   **上传已有文件（uploading an existing file）**
2. 打开电脑上的文件夹：
   `D:\Backup\Documents\deepseek-harness\default-workspace\starlight-arcana`
3. **全选里面的所有东西**（`Ctrl+A`），拖到浏览器那个大框里
4. 等它一个个列出来（文件有几十个，慢一点正常）
5. 拉到页面最下面，点绿色的 **提交更改（Commit changes）**

⚠️ 两个坑：

- **拖文件夹里面的内容，不要拖 `starlight-arcana` 这个文件夹本身**。
  拖错了会变成 `starlight-arcana/starlight-arcana/...`，编译找不到文件。
- **`.github` 这个文件夹必须一起上传**。它是隐藏文件夹，如果全选时没带上，
  就把文件夹选项里的"显示隐藏文件"打开再选一次。

## 第四步：等它编译

1. 上传完，点仓库顶部的 **自动构建（Actions）** 标签
2. 会看到一个叫 `build` 的任务，旁边是黄色小圆圈（表示正在跑）
3. **等 5 到 15 分钟**，不用管它，可以刷一下页面看状态

## 第五步：看结果

**如果是绿色 ✓（编译成功）**

1. 点那个 `build`
2. 页面往下拉，找到 **产出物（Artifacts）**
3. 点 `starlight-arcana-jar` 下载
4. 解压，里面那个 `.jar` 就是你的模组，丢进 `.minecraft\mods` 就能用

**如果是红色 ✗（编译失败）**

1. 点那个 `build`
2. 左边会列出步骤，点 **Build**
3. 往下翻，找到红色的字（一般以 `error:` 开头）
4. **把这些红字全部复制，发给我**

这就是我一直在等的东西——有了真实报错，我能一个文件一个文件修。

---

## 以后改代码怎么办

不用重新建仓库。每次改完，重复第三步（上传已有文件），把改过的文件再传一次覆盖，
Actions 会自动重新编译。

---

## 常见问题

**问：上传的时候提示文件太大？**
答：不会。整个工程不到 1 MB（`.tools`、`build`、`.gradle` 这些目录不要传）。

**问：Actions 标签找不到？**
答：穿仓库顶部那一排：`Code` `Issues` `Pull requests` `Actions` `Projects` `Wiki`，
点 `Actions` 那个。

**问：任务一直转黄圈不动？**
答：免费服务器要排队，等 10 分钟正常。超过 30 分钟再刷新看。

**问：怎么知道要传哪些文件？**
答：整个 `starlight-arcana` 文件夹里**除了**下面这些，其余全传：
`.tools`、`build`、`.gradle`、`.idea`、`tools/out`

---

## 为什么不用这台电脑编译

不是你的电脑"不是电脑"，是这台机器上 Forge 的构建工具在写 jar 时报
「只读文件系统」，但它明明可写。

我验过：JDK 17.0.8 / 17.0.21 / 21、D 盘 / C 盘临时目录、清空缓存、关闭沙箱、离线、
换 ForgeGradle 7 —— 全部一样。

**决定性证据**：一个 6 行、没有任何代码的空 Forge 工程，在这台机器上同样编译失败。
所以问题在环境，不在模组代码。

---

## 如果 GitHub 打不开

那就只能找另一台能联网的电脑，装上 IDEA 打开这个文件夹，敲：

```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1
```

原理一样：换一个没有这个毛病的环境。
