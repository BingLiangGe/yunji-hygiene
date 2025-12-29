<h1 align="center" style="margin: 30px 0 30px; font-weight: bold;">RuoYi v3.8.7</h1>
<h4 align="center">云集售卖柜商城</h4>

## 平台简介

hge.lcllq.com 120.25.73.138  
hge-device.lcllq.com 114.17.21.212
hge-test.lcllq.com 114.17.21.222
hge-device-test.lcllq.com 114.17.21.222

## 打包事项

maven的setting里配置里添加以下配置:
<servers>
<server>
<id>remote-cabinet-test</id>
<username>root</username>
<password>test_pwd</password>
</server>
<server>
<id>remote-cabinet-prd</id>
<username>root</username>
<password>prd_pwd</password>
</server>
</servers>
<profiles>
<profile>
<id>remote-cabinet-test</id>
<properties>
<serverId>remote-cabinet-test</serverId>
<server.user>root</server.user>
<server.host>192.168.1.1</server.host>
<server.port>9527</server.port>
<server.path>/app/runtime/server</server.path>
<server.command>/app/runtime/run.sh restart</server.command>
</properties>
</profile>
<profile>
<id>remote-cabinet-prd</id>
<properties>
<serverId>remote-cabinet-prd</serverId>
<server.user>root</server.user>
<server.host>192.168.1.2</server.host>
<server.port>9528</server.port>
<server.path>/app/runtime</server.path>
<server.command>/app/runtime/run.sh restart</server.command>
</properties>
</profile>
</profiles>
<activeProfiles>
<activeProfile>remote-cabinet-test</activeProfile>
</activeProfiles>

配置完成后 verify 即可上传到指定服务器，默认是remote-cabinet-test，如果想切换生产就切换不同profile(remote-cabinet-prd)执行
verify
注意的是profile的serverId必须与profile的id还有servers的server下的id，这三个ID必须保持一致，才能切换profile的时候，使用不同的server

## 内置功能

1. 用户管理：用户是系统操作者，该功能主要完成系统用户配置。
2. 部门管理：配置系统组织机构（公司、部门、小组），树结构展现支持数据权限。
3. 岗位管理：配置系统用户所属担任职务。
4. 菜单管理：配置系统菜单，操作权限，按钮权限标识等。
5. 角色管理：角色菜单权限分配、设置角色按机构进行数据范围权限划分。

## 在线体验

http://css.packifys.com/cabinet/index
admin
pwd???