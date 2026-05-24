# AI智能客服电商平台 - Electron版

## 文件说明

```
electron/
├── main.js              # Electron主进程
├── package.json         # Electron配置
├── 启动Electron.bat     # 开发模式启动
├── 打包exe.bat          # 打包成EXE
└── README.md            # 本说明文件
```

## 快速开始

### 开发模式运行

1. 双击 `启动Electron.bat`
2. 等待自动编译和启动
3. 应用会自动打开

### 打包成EXE

1. 双击 `打包exe.bat`
2. 等待编译完成
3. EXE文件在 `dist` 目录

## 源文件保留

所有源文件保留在原位置：
- `backend/` - Java后端源码
- `frontend/` - Vue前端源码
- `database/` - 数据库脚本
- `electron/` - Electron封装

## 注意事项

1. 首次运行需要编译，可能需要几分钟
2. 打包后的EXE包含所有依赖，无需安装Java或Node.js
3. 打包后的EXE约200-300MB
