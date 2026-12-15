import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'

function App() {
  return (
    <main>
      <h1>Core Banking Mock</h1>
      <p>Frontend scaffold sẵn sàng kết nối với Spring Boot API.</p>
    </main>
  )
}

createRoot(document.getElementById('root')).render(
  <StrictMode><App /></StrictMode>,
)
