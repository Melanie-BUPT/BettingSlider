# BlackJack 游戏项目

## 项目介绍
这是一个基于 Java Swing 开发的简单的二十一点 (BlackJack) 游戏。用户通过图形界面进行游戏，支持下注、要牌 (Hit)、停牌 (Stand)、加倍 (Double Down) 等操作。游戏包含主菜单和游戏对战界面，并提供了基本的游戏规则说明。

## 项目结构
- **src/**: 源代码目录
  - [OrderFlow.java](src/OrderFlow.java): 程序的入口点，负责管理应用程序的主窗口 (JFrame) 和界面切换（菜单与游戏界面）。
  - [GameDisplay.java](src/GameDisplay.java): 游戏主界面组件，负责绘制游戏场景（背景、卡牌、筹码等）以及处理游戏内的按钮事件（Hit, Stand, Double, Exit）。
  - [MenuDisplay.java](src/MenuDisplay.java): 初始菜单界面组件，提供 Play, Help, Info, Exit 选项，并展示游戏标题。
  - [AllActions.java](src/AllActions.java): 包含核心游戏逻辑，如洗牌、发牌、计算手牌点数、判断胜负、处理下注逻辑以及定时器控制的发牌动画。
  - [Card.java](src/Card.java): 定义扑克牌的数据模型（花色、点数）。
  - [Deck.java](src/Deck.java): 定义牌堆，包含洗牌和发牌功能。
- **images/**: 存放游戏所需的图片资源（背景、卡牌贴图、Logo、筹码等）。
- [Dockerfile](Dockerfile): 定义了项目的 Docker 构建环境，基于 `eclipse-temurin:21-jdk`，并预装了运行 GUI 应用所需的 X11 相关库。

## 技术栈
- **编程语言**: Java (JDK 21)
- **GUI 框架**: Java Swing (javax.swing)
- **图形库**: Java AWT (java.awt)
- **构建/运行环境**: Docker (支持 X11 转发)
