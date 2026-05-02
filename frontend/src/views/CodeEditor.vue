<template>
  <div class="code-editor-page">
    <div class="editor-header">
      <el-select v-model="language" placeholder="选择语言" style="width: 150px;">
        <el-option label="Python" value="python" />
        <el-option label="Java" value="java" />
      </el-select>

      <div class="header-actions">
        <el-button type="primary" @click="runCode" :loading="running">
          <i class="el-icon-video-play"></i> 运行代码
        </el-button>
        <el-button @click="clearCode">
          <i class="el-icon-delete"></i> 清空
        </el-button>
        <el-button type="success" @click="saveCode" v-if="isLoggedIn">
          <i class="el-icon-document-checked"></i> 保存
        </el-button>
      </div>
    </div>

    <div class="editor-container">
      <div class="editor-wrapper">
        <div class="editor-title">代码编辑器</div>
        <div ref="editorContainer" class="monaco-editor"></div>
      </div>

      <div class="output-wrapper">
        <div class="output-title">输出结果</div>
        <div class="output-content">
          <pre v-if="output">{{ output }}</pre>
          <div v-else class="empty-output">
            <i class="el-icon-document"></i>
            <p>运行代码后在此查看输出结果</p>
          </div>
        </div>
      </div>
    </div>

    <el-dialog title="保存代码" :visible.sync="saveDialogVisible" width="400px">
      <el-form :model="saveForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="saveForm.title" placeholder="请输入代码标题" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="saveForm.description"
            type="textarea"
            placeholder="请输入代码描述"
          />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="saveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSave">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import * as monaco from 'monaco-editor'
import { mapGetters } from 'vuex'
import api from '@/api'

export default {
  name: 'CodeEditor',
  data() {
    return {
      editor: null,
      language: 'python',
      output: '',
      running: false,
      saveDialogVisible: false,
      saveForm: {
        title: '',
        description: ''
      }
    }
  },
  computed: {
    ...mapGetters(['isLoggedIn'])
  },
  watch: {
    language(val) {
      if (this.editor) {
        monaco.editor.setModelLanguage(this.editor.getModel(), val)
        this.setCodeTemplate(val)
      }
    }
  },
  mounted() {
    this.initEditor()
  },
  beforeDestroy() {
    if (this.editor) {
      this.editor.dispose()
    }
  },
  methods: {
    initEditor() {
      this.editor = monaco.editor.create(this.$refs.editorContainer, {
        value: '',
        language: this.language,
        theme: 'vs-dark',
        fontSize: 14,
        minimap: { enabled: false },
        automaticLayout: true,
        scrollBeyondLastLine: false
      })
      this.setCodeTemplate(this.language)
    },
    setCodeTemplate(lang) {
      const templates = {
        python: `# Python 示例代码
# 在这里编写你的代码

def hello():
    print("Hello, AI Course!")

if __name__ == "__main__":
    hello()
`,
        java: `// Java 示例代码
// 在这里编写你的代码

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, AI Course!");
    }
}
`
      }
      this.editor.setValue(templates[lang] || '')
    },
    async runCode() {
      const code = this.editor.getValue()
      if (!code.trim()) {
        this.$message.warning('请先输入代码')
        return
      }

      this.running = true
      this.output = ''

      try {
        const res = await api.code.run({
          language: this.language,
          code: code
        })
        if (res.code === 200) {
          const result = res.data
          if (result.success) {
            this.output = result.output || '执行成功，无输出'
          } else {
            this.output = `错误:\n${result.error}`
          }
        }
      } catch (error) {
        this.output = '执行失败，请稍后重试'
      } finally {
        this.running = false
      }
    },
    clearCode() {
      this.editor.setValue('')
      this.output = ''
    },
    saveCode() {
      this.saveForm = {
        title: '',
        description: ''
      }
      this.saveDialogVisible = true
    },
    async confirmSave() {
      const code = this.editor.getValue()
      try {
        const res = await api.code.save({
          title: this.saveForm.title || '未命名代码',
          code: code,
          language: this.language,
          description: this.saveForm.description
        })
        if (res.code === 200) {
          this.$message.success('保存成功')
          this.saveDialogVisible = false
        }
      } catch (error) {
        this.$message.error('保存失败')
      }
    }
  }
}
</script>

<style scoped>
.code-editor-page {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: white;
  border-radius: 8px;
  margin-bottom: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-actions {
  display: flex;
  gap: 10px;
}

.editor-container {
  flex: 1;
  display: flex;
  gap: 15px;
  min-height: 0;
}

.editor-wrapper,
.output-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.editor-title,
.output-title {
  padding: 12px 16px;
  background: #f5f7fa;
  border-bottom: 1px solid #e6e6e6;
  font-weight: bold;
  color: #303133;
}

.monaco-editor {
  flex: 1;
  min-height: 400px;
}

.output-content {
  flex: 1;
  padding: 16px;
  background: #1e1e1e;
  color: #d4d4d4;
  font-family: 'Consolas', 'Monaco', monospace;
  overflow: auto;
}

.output-content pre {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
}

.empty-output {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #666;
}

.empty-output i {
  font-size: 48px;
  margin-bottom: 10px;
}
</style>
