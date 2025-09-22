import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import { AuthProvider } from  './context/AuthContext';
import Navbar from './components/Navbar';
import Login from  './pages/Login';
import Register from './pages/Register';
import DonorDashboard from './pages/DonorDashboard';
import RecipientDashboard from './pages/RecipientDashboard';
import Home from './pages/Home';
import AdminDashboard from './pages/AdminDashboard';
import ProfileDetails from './pages/ProfileDetails';
import RequestsDetails from './pages/RequestsDetails';
import RequestStatus from './pages/RequestStatus';
// Admin pages
import UserManagement from './pages/UserManagement';
import RequestManagement from './pages/RequestManagement';

const theme = createTheme({
  palette: {
    primary: {
      main: '#d32f2f',
    },
    secondary: {
      main: '#f44336',
    },
  },
});

function App() {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <AuthProvider>
        <Router>
          <div className="App">
            <Navbar />
            <Routes>
              <Route path="/" element={<Home />} />
              <Route path="/login" element={<Login />} />
              <Route path="/register" element={<Register />} />
              <Route path="/donor-dashboard" element={<DonorDashboard />} />
              <Route path="/recipient-dashboard" element={<RecipientDashboard />} />
              <Route path="/admin-dashboard" element={<AdminDashboard />} />
              <Route path="/profile" element={<ProfileDetails />} />
              <Route path="/requests" element={<RequestsDetails />} />
              <Route path="/history" element={<RequestStatus />} />
              {/* Admin routes */}
              <Route path="/admin/users" element={<UserManagement />} />
              <Route path="/admin/requests" element={<RequestManagement />} />
            </Routes>
          </div>
        </Router>
      </AuthProvider>
    </ThemeProvider>
  );
}

export default App;