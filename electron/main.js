const { app, BrowserWindow, Menu, shell } = require('electron')
const path = require('path')
const { spawn } = require('child_process')
const net = require('net')

let mainWindow
let backendProcess
let frontendProcess

// 检查端口是否被占用
function checkPort(port) {
  return new Promise((resolve) => {
    const server = net.createServer()
    server.listen(port, () => {
      server.close(() => resolve(false))
    })
    server.on('error', () => resolve(true))
  })
}

// 等待端口可用
function waitForPort(port, maxRetries = 30) {
  return new Promise((resolve, reject) => {
    let retries = 0
    const check = async () => {
      const inUse = await checkPort(port)
      if (!inUse) {
        resolve()
      } else if (retries < maxRetries) {
        retries++
        setTimeout(check, 1000)
      } else {
        reject(new Error(`Port ${port} not available`))
      }
    }
    check()
  })
}

// 启动后端
function startBackend() {
  const isDev = !app.isPackaged
  let jarPath

  if (isDev) {
    jarPath = path.join(__dirname, '../backend/target/ecommerce-ai-platform-1.0.0.jar')
  } else {
    jarPath = path.join(process.resourcesPath, 'app/backend.jar')
  }

  console.log('Starting backend:', jarPath)

  backendProcess = spawn('java', ['-jar', jarPath], {
    stdio: 'inherit',
    shell: true
  })

  backendProcess.on('error', (err) => {
    console.error('Backend error:', err)
  })

  return waitForPort(8080)
}

// 启动前端（开发模式）
function startFrontendDev() {
  const frontendPath = path.join(__dirname, '../frontend/user-app')

  frontendProcess = spawn('npm', ['run', 'dev'], {
    cwd: frontendPath,
    stdio: 'inherit',
    shell: true
  })

  frontendProcess.on('error', (err) => {
    console.error('Frontend error:', err)
  })

  return waitForPort(3000)
}

function createWindow() {
  mainWindow = new BrowserWindow({
    width: 1200,
    height: 800,
    title: 'AI智能客服电商平台',
    icon: path.join(__dirname, 'icon.ico'),
    webPreferences: {
      nodeIntegration: false,
      contextIsolation: true
    }
  })

  // 移除默认菜单
  Menu.setApplicationMenu(null)

  // 加载页面
  const isDev = !app.isPackaged
  if (isDev) {
    mainWindow.loadURL('http://localhost:3000')
  } else {
    mainWindow.loadFile(path.join(process.resourcesPath, 'app/frontend/index.html'))
  }

  // 打开开发者工具（开发模式）
  if (isDev) {
    mainWindow.webContents.openDevTools()
  }

  mainWindow.on('closed', () => {
    mainWindow = null
  })
}

app.whenReady().then(async () => {
  try {
    console.log('Starting backend...')
    await startBackend()
    console.log('Backend started on port 8080')

    const isDev = !app.isPackaged
    if (isDev) {
      console.log('Starting frontend...')
      await startFrontendDev()
      console.log('Frontend started on port 3000')
    }

    createWindow()
  } catch (err) {
    console.error('Failed to start:', err)
    app.quit()
  }
})

app.on('window-all-closed', () => {
  // 关闭子进程
  if (backendProcess) backendProcess.kill()
  if (frontendProcess) frontendProcess.kill()

  if (process.platform !== 'darwin') {
    app.quit()
  }
})

app.on('activate', () => {
  if (BrowserWindow.getAllWindows().length === 0) {
    createWindow()
  }
})

// 处理外部链接
app.on('web-contents-created', (event, contents) => {
  contents.setWindowOpenHandler(({ url }) => {
    shell.openExternal(url)
    return { action: 'deny' }
  })
})
