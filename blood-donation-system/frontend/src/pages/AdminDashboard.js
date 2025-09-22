import React from 'react';
import {
  Container,
  Typography,
  Grid,
  Card,
  CardContent,
  Box,
  Button,
} from '@mui/material';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const AdminDashboard = () => {
  const { user } = useAuth();
  const navigate = useNavigate();

  const handleViewUsers = () => {
    navigate('/admin/users');
  };

  const handleManageRequests = () => {
    navigate('/admin/requests');
  };

  return (
    <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
      <Typography variant="h4" gutterBottom>
        Admin Dashboard
      </Typography>
      <Typography variant="subtitle1" gutterBottom>
        Welcome back, {user?.name}!
      </Typography>

      <Grid container spacing={3}>
        <Grid size={{ xs: 12, md: 6, lg: 4 }}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Manage Users
              </Typography>
              <Typography variant="body2">
                View and manage all registered users.
              </Typography>
              <Box sx={{ mt: 2 }}>
                <Button variant="contained" size="small" onClick={handleViewUsers}>
                  View Users
                </Button>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid size={{ xs: 12, md: 6, lg: 4 }}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Donation Requests
              </Typography>
              <Typography variant="body2">
                Manage all donation requests and approvals.
              </Typography>
              <Box sx={{ mt: 2 }}>
                <Button variant="contained" size="small" onClick={handleManageRequests}>
                  Manage Requests
                </Button>
              </Box>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Container>
  );
};

export default AdminDashboard;