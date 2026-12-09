import { Routes, Route } from 'react-router'
import DemoBanner from './components/DemoBanner.jsx'
import { IS_DEMO } from './demo.js'
import TrackerListPage from './pages/TrackerListPage.jsx'
import TrackerPage from './pages/TrackerPage.jsx'

function App() {
  return (
    <>
      {IS_DEMO && <DemoBanner />}
      <Routes>
        <Route path="/" element={<TrackerListPage />} />
        <Route path="/trackers/:id" element={<TrackerPage />} />
      </Routes>
    </>
  )
}

export default App