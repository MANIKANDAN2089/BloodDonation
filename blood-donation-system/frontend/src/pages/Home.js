import React from 'react';
import {
  Container,
  Typography,
  Box,
  Button,
  Grid,
  Card,
  CardContent,
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import BloodtypeIcon from '@mui/icons-material/Bloodtype';
import PeopleIcon from '@mui/icons-material/People';
import InventoryIcon from '@mui/icons-material/Inventory';

const Home = () => {
  const navigate = useNavigate();
  const { isLoggedIn, user } = useAuth();

  const handleGetStarted = () => {
    if (isLoggedIn) {
      if (user?.role === 'ADMIN') {
        navigate('/admin-dashboard');
      } else if (user?.role === 'DONOR') {
        navigate('/donor-dashboard');
      } else if (user?.role === 'RECIPIENT') {
        navigate('/recipient-dashboard');
      }
    } else {
      navigate('/register');
    }
  };

  return (
    <Container maxWidth="lg">
      <Box sx={{ mt: 8, mb: 4 }}>
        <Typography
          variant="h2"
          component="h1"
          gutterBottom
          align="center"
          color="primary"
        >
          Blood Donation Management System
        </Typography>
        <Typography variant="h5" align="center" color="text.secondary" paragraph>
          Connecting donors with recipients to save lives
        </Typography>
        <Box sx={{ mt: 4, display: 'flex', justifyContent: 'center' }}>
          <Button
            variant="contained"
            size="large"
            onClick={handleGetStarted}
            sx={{ mr: 2 }}
          >
            {isLoggedIn ? 'Go to Dashboard' : 'Get Started'}
          </Button>
          {!isLoggedIn && (
            <Button
              variant="outlined"
              size="large"
              onClick={() => navigate('/login')}
            >
              Login
            </Button>
          )}
        </Box>
      </Box>

      <Grid container spacing={4} sx={{ mt: 4 }}>
        <Grid size={{ xs: 12, md: 4 }}>
          <Card sx={{ height: '100%' }}>
            <CardContent sx={{ textAlign: 'center', p: 4 }}>
              <BloodtypeIcon sx={{ fontSize: 60, color: 'primary.main', mb: 2 }} />
              <Typography variant="h5" component="h2" gutterBottom>
                Donate Blood
              </Typography>
              <Typography>
                Register as a donor and help save lives by donating blood.
                Your contribution can make a difference.
              </Typography>
            </CardContent>
          </Card>
        </Grid>

        <Grid size={{ xs: 12, md: 4 }}>
          <Card sx={{ height: '100%' }}>
            <CardContent sx={{ textAlign: 'center', p: 4 }}>
              <PeopleIcon sx={{ fontSize: 60, color: 'primary.main', mb: 2 }} />
              <Typography variant="h5" component="h2" gutterBottom>
                Request Blood
              </Typography>
              <Typography>
                Need blood for yourself or a loved one? Register as a recipient
                and connect with compatible donors.
              </Typography>
            </CardContent>
          </Card>
        </Grid>

        <Grid size={{ xs: 12, md: 4 }}>
          <Card sx={{ height: '100%' }}>
            <CardContent sx={{ textAlign: 'center', p: 4 }}>
              <InventoryIcon sx={{ fontSize: 60, color: 'primary.main', mb: 2 }} />
              <Typography variant="h5" component="h2" gutterBottom>
                Blood Inventory
              </Typography>
              <Typography>
                Admins can manage blood inventory and track donation requests
                to ensure efficient distribution.
              </Typography>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      <Box sx={{ mt: 8, mb: 4, textAlign: 'center' }}>
        <Typography variant="h4" component="h2" gutterBottom>
          Why Donate Blood?
        </Typography>
        <Typography variant="body1" paragraph>
          Blood donation is one of the most significant contributions that a person can
          make towards the society. It is the gift of life to someone in need.
        </Typography>
        <Typography variant="body1" paragraph>
          Every unit of blood can save up to 3 lives. Join our community of heroes
          and make a difference today.
        </Typography>
      </Box>
    </Container>
  );
};

export default Home;