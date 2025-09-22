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

const DonorDashboard = () => {
  const { user } = useAuth();
  const navigate = useNavigate();

  const handleViewProfile = () => {
    navigate('/profile');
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
        Donor Dashboard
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
                View and update your donor profile information.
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
                Donation Requests
              </Typography>
              <Typography variant="body2">
                View incoming donation requests from recipients.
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
                Donation History
              </Typography>
              <Typography variant="body2">
                Track your donation history and eligibility.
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

export default DonorDashboard;