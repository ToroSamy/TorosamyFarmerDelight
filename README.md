# 农夫乐事插件

为生存服务器提供自定义农作物与家具装饰的插件：种下种子、等待生长、收获果实，还能从图鉴里购买家具摆进自己的家。

插件自带 17 种作物与一套家具图鉴，全部基于资源包的 `CustomModelData`，不额外占用方块。

## 安装

1. 把 `TorosamyFarmerDelight.jar` 放进服务器的 `plugins/` 目录。
2. 确认已安装前置插件 **TorosamyCore**。
3. 可选：安装 **PlaceholderAPI**（可使用 `%farmer_delight_*%` 变量）、**Residence**（自动启用领地保护）。
4. 把配套资源包发放给玩家，否则自定义模型不会显示。
5. 重启服务器，插件会在 `plugins/TorosamyFarmerDelight/` 生成默认配置。

## 玩家玩法

**种植**

- 手持作物种子右键耕地上方即可种下。
- 成熟后显示完整的作物模型，未成熟时是幼苗外观。

**催熟与收获**

- 手持骨粉右键作物，可推进一个生长阶段。
- 右键成熟作物收获果实；可再生长作物（如葡萄）会自动回到幼苗阶段继续长。
- 左键作物会直接破坏，并按当前阶段掉落种子/果实。

**获取种子**

- 打草、高草、蕨、大蕨有概率掉落作物种子（概率由服主配置）。
- 也可以从商店、任务奖励等处获得。

**家具**

- 打开家具图鉴，左键槽位查看说明、右键槽位购买（具体行为由服主配置）。
- 手持家具右键方块即可摆放；摆放后看不见支撑框，只显示家具模型。
- 左键家具即可收回（非创造模式会退还家具物品）。
- 右键家具可以执行服主配置的互动命令（例如打开菜单、播放音效）。

## 命令

| 命令 | 说明 |
| --- | --- |
| `/tfd help` | 查看帮助 |
| `/tfd catalog furniture <图鉴> <玩家>` | 为玩家打开家具图鉴 |
| `/tfd give seed <作物> <玩家> [数量]` | 给予作物种子 |
| `/tfd give fruit <作物> <玩家> [数量]` | 给予作物果实 |
| `/tfd give stage <作物> <玩家> <阶段> [数量]` | 给予作物某个阶段的模型物品 |
| `/tfd give furniture <家具> <玩家> [数量]` | 给予家具 |
| `/tfd reload` | 重载全部配置 |

`/tfd give ...` 与 `/tfd reload` 需要权限 `torosamyfarmerdelight.admin`，其余命令需要 `torosamyfarmerdelight.player`。

## 服主配置

配置目录结构：

```
plugins/TorosamyFarmerDelight/
├── config.yml        # 主配置
├── lang.yml          # 提示文本
├── rate.yml          # 打草掉种概率
├── Crops/            # 作物，一个文件一种作物
└── Furniture/        # 家具图鉴，一个文件一套图鉴
```

所有文件请使用 **UTF-8** 编码保存。

### config.yml

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `default-grow-time` | `600` | 作物阶段没写 `growTime` 时使用的时间（秒） |
| `default-min-fruit-amount` | `0` | 默认果实最少掉落 |
| `default-max-fruit-amount` | `0` | 默认果实最多掉落 |
| `default-min-seed-amount` | `0` | 默认种子最少掉落 |
| `default-max-seed-amount` | `0` | 默认种子最多掉落 |
| `remove-unload-item` | `true` | 作物配置被删除后，玩家背包里的旧物品是否直接销毁 |
| `grass-drop` | `true` | 是否允许打草掉种 |
| `save-default-configs` | `true` | `Crops`、`Furniture` 文件夹为空时，是否释放插件内置的默认配置 |
| `protect-residence` | `true` | 是否使用 Residence 领地保护 |
| `grow-check-interval` | `100` | 生长检测周期（tick），最低 20 |
| `furniture-max-per-chunk` | `32` | 单个区块最多放几件家具，`0` 为不限 |
| `furniture-left-click-remove` | `true` | 是否允许左键拆除家具 |
| `furniture-right-click-interact` | `true` | 是否允许右键与家具互动 |
| `furniture-remove-range` | `4.5` | 左键拆除的判定距离（格） |
| `furniture-remove-ray-size` | `0.25` | 左键拆除的判定范围，调大更容易点到、也更易误拆 |
| `black-container` | 见默认文件 | 禁止放入作物物品的容器 |
| `catalog-default-item` | 见默认文件 | 家具图鉴空位的填充物品 |

### rate.yml

决定「打草掉种」时每种作物的概率，键是作物名（对应 `Crops/` 里的文件名），取值 `0` 到 `1` 之间，写 `0` 表示关闭该作物的打草掉落。

默认已按稀有度分好三档，合计约 `0.26`，平均每次打草约 **22%** 出种子：

```yml
# 常见作物
玉米: 0.030
大白菜: 0.020

# 少见作物
水稻: 0.012
香蕉: 0.010

# 稀有作物
火龙果: 0.003
金番茄: 0.003
```

一次打草最多掉出一种种子，概率各自独立判定后随机取一个。想整体更稀有，把所有数值按同一比例缩小即可（例如全部乘 0.3）。创造模式、手持剪刀时不会触发。

### 新增一种作物

在 `Crops/` 里新建一个 yml，**文件名就是作物名**，例如 `Crops/草莓.yml`：

```yml
stages:
  stage_1:
    material: WHEAT
    custom-model-data: 120
    growTime: 600
    minSeedAmount: 1
    maxSeedAmount: 1
  stage_2:
    material: WHEAT
    custom-model-data: 121
    growTime: 600
    minSeedAmount: 1
    maxSeedAmount: 2
    minFruitAmount: 1
    maxFruitAmount: 3

seed:
  display: "&e草莓种子"
  material: WHEAT
  custom-model-data: 118
  item-flag-list:
    - "HIDE_ATTRIBUTES"

fruit:
  display: "&e草莓"
  material: WHEAT
  custom-model-data: 119
  item-flag-list:
    - "HIDE_ATTRIBUTES"
```

| 字段 | 说明 |
| --- | --- |
| `custom-model-data` | 对应资源包里的模型编号 |
| `growTime` | 从本阶段长到下一阶段需要多少秒 |
| `minSeedAmount` / `maxSeedAmount` | 破坏或收获时掉落的种子数量，包含最小值与最大值 |
| `minFruitAmount` / `maxFruitAmount` | 破坏或收获时掉落的果实数量 |
| `reGrowthStageIndex` | 写在成熟阶段：收获后回到第几个阶段（从 0 数），用于多次收获 |

- **一次性作物**（如小麦）：不要写 `reGrowthStageIndex`，成熟右键收获后整株消失。
- **多次收获作物**（如葡萄）：在最后一个阶段写 `reGrowthStageIndex`，收获后回到该阶段继续生长。
- 阶段顺序就是文件里书写的顺序，**中间插入或删除阶段会改变已有作物的生长进度**。
- 每个阶段都建议配置 `minSeedAmount`，否则玩家在幼苗期破坏作物会连种子一起损失。

### 新增一套家具图鉴

在 `Furniture/` 里新建 yml：

```yml
catalog-name: furniture_spring_festival   # 图鉴名，/tfd catalog furniture 用这个名字
size: 54                                  # 界面大小，必须是 9 的倍数

items:
  COAL_10001:                             # 家具名，建议 <材质>_<模型编号>
    material: COAL
    custom-model-data: 10001
    display: "&6灯笼"
    catalog:
      slot: 16                            # 放在图鉴第几格
      leftClick:                          # 左键该格执行
        - '[message] &a右键消耗 300 积分购买'
        - '[close]'
      rightClick:                         # 右键该格执行
        - '[above_equal]#point# %ice_score% 300'
        - '[console] ice score take %player_name% 300'
        - '[console] ti give COAL_10001 %player_name%'
        - '[close]'
      denyCommands:                       # 条件不满足时执行
        point:
          - '[message] &c积分不足'
          - '[close]'
```

摆放后右键家具时还可以执行命令，写在可选的 `interaction` 段（不写则没有互动）：

```yml
    interaction:
      rightClick:
        - '[message] &6你摸了摸灯笼'
```

命令写法由 TorosamyCore 提供，常用前缀：`[message]` 发送消息、`[console]` 以后台身份执行、`[player]` 以玩家身份执行、`[close]` 关闭界面；条件写法如 `[above_equal]#名字# 数值`，条件不满足时执行 `denyCommands` 里同名的那组命令。

家具名在同一套图鉴内必须唯一，建议直接使用 `<材质>_<模型编号>`，方便和资源包对照。

> 自带的 `Furniture/春节10000_10033.yml` 中，目前只有 `COAL_10000`（餐车）配置了图鉴命令与互动命令，其余 33 件家具只保留了展示与槽位，需要时按上面的格式补 `catalog` / `interaction` 即可。

## 自带作物一览

资源包内共 17 种作物，全部使用 `WHEAT` 材质，模型编号如下（种子 / 果实 / 各生长阶段）：

| 作物 | 种子 | 果实 | 生长阶段 |
| --- | --- | --- | --- |
| 玉米 | 1 | 2 | 3 – 6 |
| 茄子 | 7 | 8 | 9 – 12 |
| 火龙果 | 13 | 14 | 15 – 20 |
| 大白菜 | 21 | 22 | 23 – 26 |
| 卷心菜 | 27 | 28 | 29 – 32 |
| 大蒜 | 33 | 34 | 35 – 38 |
| 葡萄 | 39 | 40 | 41 – 46 |
| 啤酒花 | 47 | 48 | 49 – 52 |
| 辣椒 | 53 | 54 | 55 – 59 |
| 菠萝 | 60 | 61 | 62 – 65 |
| 金番茄 | 66 | 67 | 68 – 71 |
| 番茄 | 72 | 73 | 74 – 77 |
| 棉花 | 78 | 79 | 80 – 82 |
| 水稻 | 83 | 84 | 85 – 88 |
| 绿豆 | 89 | 90 | 91 – 92 |
| 香蕉 | 93 | 94 | 95 – 98 |
| 橙子 | 99 | 100 | 101 – 104 |

> 资源包里还有一个「红包」模型，但当前没有对应的物品配置，暂未启用。

## 常见问题

**作物或家具显示成普通小麦、煤炭？**
资源包没有生效。确认玩家已启用资源包，且服务端已配置资源包下发。

**作物不长？**
确认下方仍是耕地（耕地干涸会连作物一起消失），并检查 `grow-check-interval` 与 `growTime` 配置。

**家具左键拆不掉？**
确认 `furniture-left-click-remove: true`；如果经常点不中，把 `furniture-remove-ray-size` 调大一点。

**家具被清实体插件删掉了？**
部分清实体插件会清理所有展示框，请把家具加入白名单。

**打草一直不出种子？**
检查 `grass-drop` 是否开启，以及 `rate.yml` 里对应的作物是否存在。

## 作者

Torosamy · https://www.bitlie.net
