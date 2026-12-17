import { Routes, Route, Navigate } from "react-router-dom";

import Login from "./pages/Login";
import Register from "./pages/Register";
import ResumeBuilder from "./components/ResumeBuilder";
import ProtectedRoute from "./components/ProtectedRoute";
import MyResumes from "./pages/MyResumes";
import ResumeHistory from "./pages/ResumeHistory";
import ResumeDetails from "./pages/ResumeDetails";
import EditResume from "./pages/EditResume";
import Dashboard from "./pages/Dashboard";
import UploadedResumes from "./pages/UploadedResumes";
import JobDescriptions from "./pages/JobDescriptions";
import ResumeMatching from "./pages/ResumeMatching";

function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      <Route
        path="/dashboard"
        element={
          <ProtectedRoute>
            <Dashboard />
          </ProtectedRoute>
        }
      />

      <Route
        path="/uploaded-resumes"
        element={
          <ProtectedRoute>
            <UploadedResumes />
          </ProtectedRoute>
        }
      />

      <Route
        path="/job-descriptions"
        element={
          <ProtectedRoute>
            <JobDescriptions />
          </ProtectedRoute>
        }
      />
      <Route
        path="/resume-matching"
        element={
          <ProtectedRoute>
            <ResumeMatching />
          </ProtectedRoute>
        }
      />


      <Route
        path="/"
        element={
          <ProtectedRoute>
            <ResumeBuilder />
          </ProtectedRoute>
        }
      />

      <Route
        path="/history"
        element={
          <ProtectedRoute>
            <ResumeHistory />
          </ProtectedRoute>
        }
      />

      <Route
        path="/resumes"
        element={
          <ProtectedRoute>
            <MyResumes />
          </ProtectedRoute>
        }
      />

      <Route
        path="/resumes/:id"
        element={
          <ProtectedRoute>
            <ResumeDetails />
          </ProtectedRoute>
        }
      />

      <Route
        path="/resumes/edit/:id"
        element={
          <ProtectedRoute>
            <EditResume />
          </ProtectedRoute>
        }
      />

      <Route path="*" element={<Navigate to="/" />} />
    </Routes>
  );
}

export default App;
