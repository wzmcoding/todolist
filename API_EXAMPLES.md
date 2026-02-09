# API 使用示例

## 前端调用示例

### 1. 使用 Fetch API (原生 JavaScript)

```javascript
// 创建 Todo
async function createTodo() {
    const response = await fetch('http://localhost:8080/api/todos', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            title: '完成项目文档',
            description: '编写技术文档',
            priority: 'HIGH',
            dueDate: '2024-12-31T23:59:59'
        })
    });
    
    const data = await response.json();
    console.log('创建成功:', data);
}

// 获取 Todo 列表
async function getTodoList(page = 0, size = 10, status = null) {
    let url = `http://localhost:8080/api/todos?page=${page}&size=${size}`;
    if (status) {
        url += `&status=${status}`;
    }
    
    const response = await fetch(url);
    const data = await response.json();
    console.log('Todo 列表:', data);
}

// 更新 Todo
async function updateTodo(id, updates) {
    const response = await fetch(`http://localhost:8080/api/todos/${id}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(updates)
    });
    
    const data = await response.json();
    console.log('更新成功:', data);
}

// 删除 Todo
async function deleteTodo(id) {
    const response = await fetch(`http://localhost:8080/api/todos/${id}`, {
        method: 'DELETE'
    });
    
    const data = await response.json();
    console.log('删除成功:', data);
}
```

### 2. 使用 Axios (推荐)

```javascript
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/todos';

// 创建 Axios 实例
const apiClient = axios.create({
    baseURL: API_BASE_URL,
    headers: {
        'Content-Type': 'application/json'
    }
});

// 添加响应拦截器处理统一响应格式
apiClient.interceptors.response.use(
    response => response.data,
    error => {
        console.error('API 错误:', error);
        return Promise.reject(error);
    }
);

// 创建 Todo
export const createTodo = async (todoData) => {
    return await apiClient.post('/', todoData);
};

// 获取 Todo 列表
export const getTodoList = async (params = {}) => {
    return await apiClient.get('/', { params });
};

// 获取单个 Todo
export const getTodoById = async (id) => {
    return await apiClient.get(`/${id}`);
};

// 更新 Todo
export const updateTodo = async (id, updates) => {
    return await apiClient.put(`/${id}`, updates);
};

// 删除 Todo
export const deleteTodo = async (id) => {
    return await apiClient.delete(`/${id}`);
};

// 批量删除
export const batchDeleteTodos = async (ids) => {
    return await apiClient.delete('/batch', { data: ids });
};

// 获取即将到期的任务
export const getUpcomingTodos = async (days = 7) => {
    return await apiClient.get('/upcoming', { params: { days } });
};

// 获取已过期的任务
export const getOverdueTodos = async () => {
    return await apiClient.get('/overdue');
};
```

### 3. React 示例

```jsx
import React, { useState, useEffect } from 'react';
import { getTodoList, createTodo, updateTodo, deleteTodo } from './api/todoApi';

function TodoList() {
    const [todos, setTodos] = useState([]);
    const [loading, setLoading] = useState(false);
    const [newTodo, setNewTodo] = useState({
        title: '',
        description: '',
        priority: 'MEDIUM'
    });

    // 加载 Todo 列表
    const loadTodos = async () => {
        setLoading(true);
        try {
            const response = await getTodoList({ page: 0, size: 20 });
            setTodos(response.data.content);
        } catch (error) {
            console.error('加载失败:', error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadTodos();
    }, []);

    // 创建 Todo
    const handleCreate = async (e) => {
        e.preventDefault();
        try {
            await createTodo(newTodo);
            setNewTodo({ title: '', description: '', priority: 'MEDIUM' });
            loadTodos(); // 重新加载列表
        } catch (error) {
            console.error('创建失败:', error);
        }
    };

    // 更新状态
    const handleStatusChange = async (id, newStatus) => {
        try {
            await updateTodo(id, { status: newStatus });
            loadTodos();
        } catch (error) {
            console.error('更新失败:', error);
        }
    };

    // 删除 Todo
    const handleDelete = async (id) => {
        if (window.confirm('确定要删除吗?')) {
            try {
                await deleteTodo(id);
                loadTodos();
            } catch (error) {
                console.error('删除失败:', error);
            }
        }
    };

    return (
        <div className="todo-list">
            <h1>Todo List</h1>
            
            {/* 创建表单 */}
            <form onSubmit={handleCreate}>
                <input
                    type="text"
                    value={newTodo.title}
                    onChange={e => setNewTodo({...newTodo, title: e.target.value})}
                    placeholder="标题"
                    required
                />
                <textarea
                    value={newTodo.description}
                    onChange={e => setNewTodo({...newTodo, description: e.target.value})}
                    placeholder="描述"
                />
                <select
                    value={newTodo.priority}
                    onChange={e => setNewTodo({...newTodo, priority: e.target.value})}
                >
                    <option value="LOW">低</option>
                    <option value="MEDIUM">中</option>
                    <option value="HIGH">高</option>
                    <option value="URGENT">紧急</option>
                </select>
                <button type="submit">创建</button>
            </form>

            {/* Todo 列表 */}
            {loading ? (
                <p>加载中...</p>
            ) : (
                <ul>
                    {todos.map(todo => (
                        <li key={todo.id}>
                            <h3>{todo.title}</h3>
                            <p>{todo.description}</p>
                            <span>状态: {todo.statusDescription}</span>
                            <span>优先级: {todo.priorityDescription}</span>
                            <button onClick={() => handleStatusChange(todo.id, 'COMPLETED')}>
                                完成
                            </button>
                            <button onClick={() => handleDelete(todo.id)}>
                                删除
                            </button>
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
}

export default TodoList;
```

### 4. Vue 3 示例

```vue
<template>
  <div class="todo-list">
    <h1>Todo List</h1>
    
    <!-- 创建表单 -->
    <form @submit.prevent="handleCreate">
      <input v-model="newTodo.title" placeholder="标题" required />
      <textarea v-model="newTodo.description" placeholder="描述"></textarea>
      <select v-model="newTodo.priority">
        <option value="LOW">低</option>
        <option value="MEDIUM">中</option>
        <option value="HIGH">高</option>
        <option value="URGENT">紧急</option>
      </select>
      <button type="submit">创建</button>
    </form>

    <!-- Todo 列表 -->
    <div v-if="loading">加载中...</div>
    <ul v-else>
      <li v-for="todo in todos" :key="todo.id">
        <h3>{{ todo.title }}</h3>
        <p>{{ todo.description }}</p>
        <span>状态: {{ todo.statusDescription }}</span>
        <span>优先级: {{ todo.priorityDescription }}</span>
        <button @click="handleStatusChange(todo.id, 'COMPLETED')">完成</button>
        <button @click="handleDelete(todo.id)">删除</button>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { getTodoList, createTodo, updateTodo, deleteTodo } from '@/api/todoApi';

const todos = ref([]);
const loading = ref(false);
const newTodo = ref({
  title: '',
  description: '',
  priority: 'MEDIUM'
});

const loadTodos = async () => {
  loading.value = true;
  try {
    const response = await getTodoList({ page: 0, size: 20 });
    todos.value = response.data.content;
  } catch (error) {
    console.error('加载失败:', error);
  } finally {
    loading.value = false;
  }
};

const handleCreate = async () => {
  try {
    await createTodo(newTodo.value);
    newTodo.value = { title: '', description: '', priority: 'MEDIUM' };
    loadTodos();
  } catch (error) {
    console.error('创建失败:', error);
  }
};

const handleStatusChange = async (id, newStatus) => {
  try {
    await updateTodo(id, { status: newStatus });
    loadTodos();
  } catch (error) {
    console.error('更新失败:', error);
  }
};

const handleDelete = async (id) => {
  if (confirm('确定要删除吗?')) {
    try {
      await deleteTodo(id);
      loadTodos();
    } catch (error) {
      console.error('删除失败:', error);
    }
  }
};

onMounted(() => {
  loadTodos();
});
</script>
```

## cURL 测试命令

```bash
# 创建 Todo
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "完成项目文档",
    "description": "编写技术文档",
    "priority": "HIGH"
  }'

# 获取 Todo 列表
curl http://localhost:8080/api/todos?page=0&size=10

# 获取单个 Todo
curl http://localhost:8080/api/todos/1

# 更新 Todo
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "status": "IN_PROGRESS",
    "priority": "MEDIUM"
  }'

# 删除 Todo
curl -X DELETE http://localhost:8080/api/todos/1

# 批量删除
curl -X DELETE http://localhost:8080/api/todos/batch \
  -H "Content-Type: application/json" \
  -d '[1, 2, 3]'
```
