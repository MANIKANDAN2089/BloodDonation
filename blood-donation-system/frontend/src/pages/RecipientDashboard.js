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

const RecipientDashboard = () => {
  const { user } = useAuth();
  const navigate = useNavigate();

  const handleViewProfile = () => {
    navigate('/profile');
  };

  const handleNewRequest = () => {
    navigate('/requests');
  };

  const handleViewRequests = () => {
    navigate('/requests');
  };

  const handleViewHistory = () => {
    navigate('/history');
  };

  return (
    <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
      <Typography variant="h4" gutterBottom>
        Recipient Dashboard
      </Typography>
      <Typography variant="subtitle1" gutterBottom>
        Welcome back, {user?.name}!
      </Typography>

      <Grid container spacing={3}>
        <Grid size={{ xs: 12, md: 6, lg: 4 }}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                My Profile
              </Typography>
              <Typography variant="body2">
                View and update your recipient profile information.
              </Typography>
              <Box sx={{ mt: 2 }}>
                <Button variant="contained" size="small" onClick={handleViewProfile}>
                  View Profile
                </Button>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid size={{ xs: 12, md: 6, lg: 4 }}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Request Blood
              </Typography>
              <Typography variant="body2">
                Create a new blood donation request.
              </Typography>
              <Box sx={{ mt: 2 }}>
                <Button variant="contained" size="small" onClick={handleNewRequest}>
                  New Request
                </Button>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid size={{ xs: 12, md: 6, lg: 4 }}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                My Requests
              </Typography>
              <Typography variant="body2">
                Track your blood donation requests.
              </Typography>
              <Box sx={{ mt: 2 }}>
                <Button variant="contained" size="small" onClick={handleViewRequests}>
                  View Requests
                </Button>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        <Grid size={{ xs: 12, md: 6, lg: 4 }}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Request History
              </Typography>
              <Typography variant="body2">
                View your donation request history.
              </Typography>
              <Box sx={{ mt: 2 }}>
                <Button variant="contained" size="small" onClick={handleViewHistory}>
                  View History
                </Button>
              </Box>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Container>
  );
};

export default RecipientDashboard;