This mod adds ability to override properties of blocks in one config file.

For now, you can override block's:
  - Breaktime: how long does it take for the block to break(-1 is indestructable).
  - Blast: blast protection(-1 is also inblastable :) ).
  - Drops: what the block drops if it's mined with correct tool
  - Tools: tools compatible with the block

Also, I plan on extending the list of properites you can chainge and maybe even add some item tinkering

Example config:

```
overrides = [
   {
       id = "minecraft:bedrock"
       breaktime = 0
       blast = -1.0
       drops = [ "minecraft:bedrock" ]
       tools = [ "none" ]
   },
   {
       id = "minecraft:obsidian"
       breaktime = -1.0
       blast = 0.0
       drops = [ "minecraft:diamond", "minecraft:obsidian" ]
       tools = [ "minecraft:diamond_pickaxe", "minecraft:diamond_shovel" ]
   }
]
```
