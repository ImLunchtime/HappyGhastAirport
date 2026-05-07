# HappyGhastAirport（乐魂机场）

一个基于 Paper 的“乐魂机场”插件：管理员创建机场（范围/控制台告示牌/生成点），玩家在控制台打开界面租赁一只乐魂，起飞离开后再进入任意机场范围即可自动归还并结算。

## 前置与兼容

- 服务端：Paper 1.21.11（插件以 Paper API 构建）
- Java：21
- 经济：Vault + 任意 Economy 实现（例如 XConomy、EssentialsX Economy 等）

## 安装

1. 将本插件 jar 放入 `plugins/`
2. 确保 `plugins/` 下存在 `Vault` 与一个经济插件
3. 启动/重启服务器，插件会生成：
   - `plugins/HappyGhastAirport/config.yml`
   - `plugins/HappyGhastAirport/airports.yml`
   - `plugins/HappyGhastAirport/rentals.yml`

## 权限

- `happyghastairport.admin`：管理机场（默认 OP）

## 管理员快速开始（创建一个可用机场）

假设机场 ID 为 `a1`：

1. 创建机场
   - `/hga airport create a1`
2. 设置机场范围
   - 手持 `config.yml` 中 `airport.wand.material` 对应的物品（默认 `STICK`）
   - 对角线两点选区：
     - 左键方块：设置点 A
     - 右键方块：设置点 B
   - 写入范围：
     - `/hga airport setregion a1`
3. 设置生成点（乐魂生成位置）
   - 站在希望生成的位置（含朝向）
   - `/hga airport setspawn a1`
4. 绑定控制台（任意告示牌方块）
   - 看着一个告示牌（距离 6 格内）
   - `/hga airport setconsole a1`
5. 测试
   - 让玩家右键该告示牌打开界面并点击“租赁”

## 挽具说明

- `config.yml -> happy_ghast.harness.material` 建议设置为 `LIGHT_BLUE_HARNESS` 这类材质名（`<颜色>_HARNESS`）
- 该物品会被装备到快乐恶魂的 `BODY` 槽位，生成后应当能直接看到挽具；玩家也可正常用挽具右键穿戴/用剪刀拆卸（原版机制）

## 玩家使用方式

1. 右键机场控制台（告示牌）
2. 在界面中点击“租赁一只乐魂”
3. 起飞离开机场范围
4. 进入任意机场范围会自动归还并结算

## 指令

- `/hga help`
- `/hga reload`
- `/hga airport create <id>`
- `/hga airport delete <id>`
- `/hga airport list`
- `/hga airport setregion <id>`
- `/hga airport setspawn <id>`
- `/hga airport setconsole <id>`

说明：
- `<id>` 仅允许：`a-z 0-9 _ -`，长度 1-32；会自动转为小写

## 结算逻辑（快乐恶魂）

- 租赁时：
  - 收取一次押金 `rent.deposit`
  - 在机场生成点生成一只快乐恶魂（`HAPPY_GHAST`，可在 `happy_ghast.entity_type` 配置），并可配置：
    - 挽具（材质/颜色回退）
    - `GENERIC_FLYING_SPEED`（尽力通过注册表解析属性）
- 归还时（满足“离开始发机场范围后，再进入任意机场范围”）：
  - 删除该乐魂
  - 退还押金
  - 按 `pricing.mode` 扣除一次租赁费用（固定/距离/时长）

## 数据文件

- `airports.yml`：机场定义
  - `region`：范围（方块坐标 cuboid）
  - `console`：控制台告示牌方块坐标
  - `spawn`：生成点（精确坐标+朝向）
- `rentals.yml`：租赁记录（用于重启后恢复；也会尝试从实体 PDC 恢复）
