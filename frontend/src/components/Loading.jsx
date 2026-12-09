import { useEffect, useState } from 'react'
import { IS_DEMO } from '../demo.js'

// Spinner for page loads. The demo's free server sleeps when idle, so explain a long wait.
function Loading() {
  const [slow, setSlow] = useState(false)

  useEffect(() => {
    if (!IS_DEMO) return
    const timer = setTimeout(() => setSlow(true), 3000)
    return () => clearTimeout(timer)
  }, [])

  return (
    <div role="status" aria-label="Loading">
      <div className="spinner" />
      {slow && (
        <p className="loading-note">Waking up the demo server. This can take a minute or two.</p>
      )}
    </div>
  )
}

export default Loading
