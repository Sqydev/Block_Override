This mod adds ability to override properties of blocks in one config file.

For now, you can override block's:
  - Breaktime: how long does it take for the block to break(-1 is indestructable).
  - Blast: blast protection(-1 is inblastable :) ).
  - Drop: what the block drops if it's mined with correct tool(will add multiples later)
  - Tool: tool that's compatible with the block(will add multiples later)

Also, I plan on extending the list of properites you can chainge and maybe even add some item tinkering

Example config:

```
overrides = [
   {
       id = "minecraft:bedrock"
       breaktime = 0
       blast = -1.0
       drop = "minecraft:bedrock"
       tool = "none"
   },
   {
       id = "minecraft:obsidian"
       breaktime = -1.0
       blast = 0.0
       drop = "minecraft:diamond"
       tool = "minecraft:diamond_pickaxe"
   }
]
```
