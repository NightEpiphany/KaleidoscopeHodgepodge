# Kaleidoscope: Hodgepodge 
# 森罗物语：杂烩

[English](#english-version) | [简体中文](#chinese-version)

![Minecraft](https://img.shields.io/badge/Minecraft-Java%201.21.1|%2026.x-brightgreen)
![Fabric](https://img.shields.io/badge/Loader-Fabric|%20Neoforge-orange)
![License](https://img.shields.io/badge/License-MIT-blue)

![Kaleidoscope Hodgepodge showcase](img/banner.png)

<a id="english-version"></a>

## English

Kaleidoscope: Hodgepodge is an add-on for **Kaleidoscope: Cookery** that lets you take dishes apart and rearrange their ingredients into your own meals.

Collect ingredient models with Wrapping Bags, place them freely on plates and soup bowls, rotate each piece, and keep the finished arrangement when you pick it back up.

### Requirements

- Minecraft Java Edition 26.4.1 (Fabric)
- Fabric Loader 0.20.0 or newer and Fabric API 0.170 or newer
- Forge Config API Port 26.4.4 or newer
- Kaleidoscope: Cookery 1.8.0 or newer
- Java 25 or newer

### Getting Ingredients

The Wrapping Bag has two modes. Hold **Shift** and right-click to switch between them.

**Storage Mode**

- Right-click a complete, untouched dish to pack all of its available ingredient models. The original dish is consumed.
- A dish that has already been eaten cannot be packed.
- A complete vanilla Cake can also be packed as one large ingredient model. A cake with any slices missing cannot be packed.
- Stackable foods provide one ingredient at a time.
- Right-click an individual ingredient on a custom plate or bowl to return only that ingredient to the bag.
- Each bag holds up to **9 ingredient models**.

The bag tooltip shows its current mode, contained ingredients, and their source dish or dishes. Filled and empty bags also use different item appearances.

In Creative Mode, the **Kaleidoscope: Packs** tab contains a pre-filled Wrapping Bag for every currently supported ingredient model.

### Creating a Custom Dish

Place any supported plate or a Porcelain Soup Bowl, then switch a filled Wrapping Bag to **Placement Mode**.

- **Right-click** a plate or bowl to place the next ingredient from the bag.
- **Left-click** the container while holding the bag to rotate the next ingredient clockwise by 90 degrees.
- A black outline previews the ingredient's size and position.
- A dark blue outline shows the available placement area.
- Existing ingredients have their own physical size, so aiming at a top or side places new ingredients around them instead of through them.
- Ingredients that do not suit the selected plate or soup bowl cannot be placed there.

An empty bag in Placement Mode will not change the container and will display a reminder.

### Plates and Bowls

| Container | Maximum ingredients | Placement space (width x height x depth) |
| --- | ---: | ---: |
| Wooden Plate | 20 | 16 x 16 x 16 pixels |
| Porcelain Plate | 40 | 16 x 32 x 16 pixels |
| Medium Porcelain Plate | 80 | 32 x 32 x 16 pixels |
| Large Porcelain Plate | 360 | 42 x 32 x 42 pixels |
| Porcelain Soup Bowl | 40 | 16 x 32 x 16 pixels |

Wooden plates offer a compact arrangement area. Porcelain containers provide twice the vertical space for taller and more elaborate compositions.

The Medium Porcelain Plate occupies two adjacent blocks. The Large Porcelain Plate occupies a 3 x 3 area and is placed around the block you target; placement fails if any part of that area is obstructed. Their ingredient spaces are continuous across block boundaries, so models can be positioned across the seams instead of being confined to one block at a time.

Both multi-block plates can be waterlogged. Breaking or clearing the structure restores water independently in every part that contained it.

### Soup Base

A newly crafted Porcelain Soup Bowl includes a soup base. Finishing a custom soup consumes both its ingredients and the soup base, leaving a bowl without soup.

Place that bowl in the world and right-click it with **Pork Bone Soup** from Kaleidoscope: Cookery to refill the soup base. The Pork Bone Soup is consumed and returns a regular Minecraft Bowl.

### Carrying Your Creations

Breaking a plate or bowl that contains ingredients preserves the complete arrangement on the dropped item. Placing it again restores every ingredient, position, and rotation.

Empty containers drop normally in Survival Mode. In Creative Mode, only containers holding a custom arrangement are preserved as drops.

### Lunch Box

A lunchbox is a highly customizable tool for arranging ingredient models. It has a total of 15 slots, and each slot can hold 16 models of the same type. You can open the GUI to select and preview the models you want to place and arrange them freely.

### Naming Dishes

Rename a custom dish in an anvil, or right-click a placed dish containing ingredients with a renamed Name Tag. A successful Name Tag use consumes one tag. Unnamed or blank tags and empty dishes cannot be used this way. On Medium and Large Porcelain Plates, naming any part names the entire dish. Names are stored in the `kaleidoscope_hodgepodge:dish_name` component on dropped items and survive placing the dish again. Anvil renaming and name removal update this component too.

Recorded recipes show an optional `Dish Name :` row above the author. Binding a named recipe temporarily overrides the destination dish's name across the whole plate. Manually unlocking cancels that inheritance and restores any independently assigned name; completing the recipe keeps its name on the finished dish. Name Tags cannot rename a recipe-locked dish. Existing unnamed recipes remain compatible and do not show a name row.

### Hodgepodge Recipe

Hodgepodge Recipe is a special variant for KC recipe item. When right-clicking a finished hodgepodge dish with an empty recipe, the detailed ingredients and structure will be recorded.  

With a recorded hodgepodge recipe, you can easily copy your friends' innovative creation & share your dish with others as well!  

How to use it? Hold the recorded recipe, then right click the corresponding container. The container will enter a locked state, and only accepts the specified ingredients, till the whole recipe ends(Or a second right click to unlock).  

You don't need to adjust the pos & rot for the ingredient model, it will configure them for you automatically.  

You can keep recorded Hodgepodge recipes and regular recipes in the same Recipe Binder. Pick up a recipe in your inventory and right-click the binder to insert it. Hover over the binder to preview the finished dishes.

Hold the binder in your main hand and left-click the air to open the recipe selector. Scroll to a recipe and left-click to confirm, or right-click to clear the selection and close the selector. With a Hodgepodge recipe selected, right-click the matching empty container to lock it. Use the same recipe again to unlock it.

For Medium and Large Porcelain Plates, recording, locking, placement progress, and unlocking apply to the entire plate, regardless of which part you click. Recipes preserve ingredients across block seams and adapt Medium Plate layouts to the destination plate's facing. Every part must be empty before binding a recipe.

Multi-block recipes recorded before this fix may contain incomplete contents or part-local coordinates. Record those recipes again from the original dish before copying it.

New recipes store the creator's UUID, name, and server-provided skin texture properties when recorded. This author snapshot travels with the recipe through multiplayer transfers and world saves, so the creator does not have to be online. The tooltip shows a flat face avatar with its hat layer rather than a player-head item. Skin images load asynchronously using Minecraft's skin cache; a default avatar is shown while loading or if the skin is unavailable. Servers without skin texture properties can still preserve the author's name.

Older recipes containing only a UUID remain readable and try to resolve the author as a fallback. Re-record them to persist the author snapshot. Update both the server and clients together, as recipe network data now includes the author profile.

### Eating Custom Dishes

- Hold a customized plate or bowl and use it in the air to eat the whole dish. Nutrition, saturation, and status effects from every ingredient are combined, and the empty container is returned afterward.
- Right-click a placed custom dish with an empty hand to eat one random ingredient. The container is returned when the final ingredient is eaten.
- Decorative ingredients marked as non-nutritional provide no hunger, saturation, or status effects.
- Some large ingredient models represent several portions. Their hunger value is multiplied by the number of portions represented by the model.
- You can rename your custom dish via name tag or anvil. Once recorded by recipe item, the name of the dish will also inherit to the new one.

### Dish data commands

Use `/hodgepodge export` while holding a custom dish to receive a clickable chat message that copies its complete data code. Import data with a player target immediately after `dish`:

`/hodgepodge import dish <target> <code>`

`<target>` accepts player names and selectors such as `@a`, `@e`, `@n`, `@p`, `@r`, and `@s`. Any non-player entities selected by `@e` or `@n` are ignored; the command fails when no player is selected. The import command may be run from a command block, which avoids the chat input length restriction.

<a id="chinese-version"></a>

![Kaleidoscope Hodgepodge showcase2](img/banner2.png)

![Kaleidoscope Hodgepodge showcase5](img/banner5.png)

![Kaleidoscope Hodgepodge showcase6](img/banner6.png)

## 简体中文

森罗物语：杂烩是 **森罗物语：厨房** 的附属模组。它可以将菜品拆分成材料模型，再由玩家自由组合成属于自己的菜品。

使用打包纸袋收集材料，在盘子和汤碗中自由摆放、旋转每个模型；完成后的整套摆盘也可以被收起并带走。

### 前置需求

- Minecraft Java 版 26.4.1（Fabric）
- Fabric Loader 0.20.0 或更高版本，Fabric API 0.170 或更高版本
- Forge Config API Port 26.4.4 或更高版本
- 森罗物语：厨房 1.8.0 或更高版本
- Java 25 或更高版本

### 获取材料

打包纸袋拥有两种模式。按住 **Shift** 并点击右键即可切换。

**收纳模式**

- 对完整且从未食用过的菜品右键，会将它包含的材料模型全部装入纸袋，同时消耗原菜品。
- 已经被吃过的菜品不能打包。
- 完整的原版蛋糕也可以作为一个大型材料模型打包；缺少任何一片的蛋糕都不能打包。
- 对可堆叠食物右键，每次可以收取一个材料。
- 对准自定义盘碗中的单个材料右键，只会将指向的材料收回纸袋。
- 每个纸袋最多容纳 **9 个材料模型**。

纸袋的提示框会显示当前模式、内含材料，以及材料对应的一个或多个来源菜品。空纸袋与装有材料的纸袋也会使用不同的物品外观。

在创造模式中，可以通过 **森罗物语：打包食材** 物品栏直接获取每一种当前支持的材料纸袋。

### 制作自定义菜品

放置任意受支持的盘子或瓷汤碗，然后将装有材料的纸袋切换至 **放置模式**。

- 对盘碗点击 **右键**，放下纸袋中的下一个材料。
- 手持纸袋对容器点击 **左键**，让下一个材料顺时针旋转 90 度。
- 黑色线框会预览材料的尺寸与放置位置。
- 深蓝色线框会显示容器的可放置空间。
- 已放置材料拥有实际体积，对准它的顶面或侧面时，新材料会围绕它摆放，不会穿过已有模型。
- 不适合当前盘子或汤碗的材料无法放入。

放置模式下使用空纸袋不会改变容器，并会显示提示信息。

### 盘子与汤碗

| 容器 | 材料数量上限 | 摆放空间（宽 x 高 x 深） |
| --- | ---: | ---: |
| 木盘 | 20 | 16 x 16 x 16 像素 |
| 瓷盘 | 40 | 16 x 32 x 16 像素 |
| 中型瓷盘 | 80 | 32 x 32 x 16 像素 |
| 大型瓷盘 | 360 | 42 x 32 x 42 像素 |
| 瓷汤碗 | 40 | 16 x 32 x 16 像素 |

木盘适合紧凑的小型摆盘。瓷制容器拥有两倍的垂直空间，可以容纳更高、更复杂的组合。

中型瓷盘横跨相邻的两格方块。大型瓷盘占据 3 x 3 区域，并以玩家指向的方块为中心尝试放置；区域内存在阻挡时会放置失败。两种多方块瓷盘的材料空间均跨方块连续，模型可以横跨接缝摆放，不会被限制在单独的 16 x 16 平面中。

两种多方块瓷盘都支持含水。结构被破坏或清除时，每个原本含水的部分都会分别恢复水源。

### 汤底

新合成的瓷汤碗自带汤底。自定义汤品被完全吃完后，材料和汤底都会被消耗，返还的瓷汤碗不再含有汤底。

将无汤底的瓷汤碗放在世界中，再使用 **森罗物语：厨房的骨头汤** 右键，即可重新加入汤底。骨头汤会被消耗，并返还一个原版木碗。

### 携带你的作品

破坏装有材料的盘子或汤碗时，掉落物会完整保留当前摆盘。再次放置后，每个材料的位置和旋转角度都会恢复。

空容器在生存模式下正常掉落。创造模式下，只有包含自定义摆盘的容器会保留为掉落物。

### 午餐盒

午餐盒是一种自定义化程度很高的食材模型摆放工具。它一共含有15个槽位，每个槽位可以容纳16个同种类模型，你可以打开GUI选择和预览将要放置的模型，自由摆放。

### 菜品命名

可以在铁砧中给杂烩菜品命名，也可以用已重命名的命名牌右键含有食材的已放置菜品，成功后消耗一个命名牌。未命名或名称为空白的命名牌，以及整盘没有食材的容器，不会触发命名。中型和大型瓷盘可以点击任意一格给整道菜命名。掉落物通过 `kaleidoscope_hodgepodge:dish_name` 自定义组件保存名称，再次摆放后仍保留；铁砧改名和清除名称也会同步更新该组件。

记录命名菜品后，菜谱在作者信息上方显示菜品名称，未命名则不显示这一行。绑定命名菜谱后，目标整盘临时继承菜名；手动解除锁定会撤销继承、恢复此前独立设置的名称，正常完成菜谱则将继承名称保留在成品上。锁定期间不能用命名牌改名。旧的无名称菜谱保持兼容。

### 杂烩特供菜谱

杂烩菜谱是普通森罗厨房菜谱的一个特殊变种。 当你用森罗菜谱对着已完成的杂烩菜谱右键时，菜品所有的食材和结构数据都会被记录下来。

当你有了这个菜谱后，你就可以轻松复制别人的作品，同时也能愉快的和朋友们分享你的创意了！

该如何使用呢？ 手持已记录的菜谱，并对着对应空容器右键。 容器方块会进入锁定状态，并只接受菜谱记录的特定食材，直到配方完工（或再次菜谱右键解除）。

你不必手动调整食材模型的位置和旋转角度，游戏会为你自动配置。

已记录的杂烩菜谱可以和普通菜谱一起放入森罗厨房的菜谱夹。在背包中拿起菜谱，右键点击菜谱夹即可放入。将鼠标悬停在菜谱夹上可以预览成品。

主手拿着菜谱夹，对空左键打开选单，滚动滚轮切换菜谱，左键确认，右键清除选择并关闭选单。选好杂烩菜谱后，右键对应的空容器即可锁定摆盘，再用同一份菜谱右键可解除锁定。

中型和大型瓷盘的记录、锁定、摆放进度及解锁均作用于整盘，与点击哪一格无关。跨方块接缝的食材会保留正确位置，中型瓷盘的摆盘也会随目标盘子的朝向转换。绑定菜谱前，整盘所有格子都必须为空。

此修复之前记录的多方块菜谱可能缺少其他格子的食材，或保存了单格局部坐标；复制前请对原菜品重新记录菜谱。

新菜谱会在记录时保存作者的 UUID、名称以及服务器提供的皮肤材质属性。这份作者快照会随菜谱在多人服务器中传递并写入存档，不要求作者在线。提示框显示叠加帽子层的二维脸部头像，不再渲染玩家头颅物品。皮肤图片通过 Minecraft 皮肤缓存异步加载，加载期间或皮肤不可用时暂用默认头像；未提供皮肤属性的服务器仍可保存作者名称。

旧版仅含 UUID 的菜谱仍可读取，并尝试查询作者作为回退；如需持久保存作者快照，请重新记录。菜谱网络数据已新增作者档案，服务器与客户端需要同时更新。

### 食用自定义菜品

- 手持自定义盘装菜品或汤品，对着空气长按右键即可一次吃完整份菜品。所有材料的饱食度、饱和度与状态效果会合并生效，食用后返还空容器。
- 空手右键放置在世界中的自定义菜品，会随机吃掉一个材料。吃完最后一个材料后返还空容器。
- 标记为无营养的装饰材料不会提供饱食度、饱和度或状态效果。
- 部分大型材料模型代表多份食物，食用时会根据模型代表的份数成倍提供饱食度。
- 使用命名牌或铁砧可以为你的菜品命名，在被食谱记录后该名称也会继承。

### 菜品数据指令

手持自定义菜品输入 `/hodgepodge export`，聊天栏会显示可点击复制完整数据的消息。导入时在 `dish` 后先填写玩家目标：

`/hodgepodge import dish <目标> <代码>`

`<目标>` 支持玩家名称以及 `@a`、`@e`、`@n`、`@p`、`@r`、`@s`。`@e` 或 `@n` 选中的非玩家实体会被忽略；没有选中玩家时指令失败。导入可以由命令方块执行，以避开聊天栏的长度限制。

![Kaleidoscope Hodgepodge showcase3](img/banner3.png)
![Kaleidoscope Hodgepodge showcase4](img/banner4.png)
