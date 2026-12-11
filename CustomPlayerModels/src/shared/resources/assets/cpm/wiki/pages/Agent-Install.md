
<a name="installation"/>

# Installation
The Minecraft 1.2.5 version of CPM requires special installation, pick one of the options below:  
- [Java Agent Install](#java-agent-installation)
- [NilLoader Install](#nilloader-installation)

This version of CPM comes with a 'Single Player Commands' like mod included.  
Add the `-Dcpmcore.spc=true` JVM argument to enable.  
Supported commands:  
gamemode, tp, time, give, toggledownfall, cpm, cpmclient

<a name="java-agent-installation"/>

## Java Agent Installation
1. Copy the CPM jar into your `.minecraft` folder.  
2. Then add the following JVM argument:  
`-javaagent:CustomPlayerModels-1.2.5-<version>.jar`
Replace the `<version>` with the version you installed.  

You have to update the JVM argument when updating CPM.

Minecraft Forge 1.2.5 is required

<a name="nilloader-installation"/>

## NilLoader installation
1. Install [NilLoader](https://git.sleeping.town/exa/NilLoader)
2. Put the CPM mod jar into `mods` or `nilmods`

Minecraft Forge 1.2.5 is required
