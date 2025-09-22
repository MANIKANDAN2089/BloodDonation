import React, { useState, useEffect } from 'react';
import {
  Container,
  Paper,
  Typography,
  Box,
  Card,
  CardContent,
  Button,
  TextField,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Alert,
  Chip,
  Grid,
  IconButton,
} from '@mui/material';
import { ArrowBack } from '@mui/icons-material';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';

const ProfileDetails = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [editOpen, setEditOpen] = useState(false);
  const [editData, setEditData] = useState({
    name: '',
    phone: '',
    location: '',
    requiredDate: '',
  });
  const [updateLoading, setUpdateLoading] = useState(false);
  const [success, setSuccess] = useState('');

  useEffect(() => {
    if (user) fetchProfile();
  }, [user]);

  const fetchProfile = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`http://localhost:8080/api/profiles/user/${user?.id}`);
      setProfile(response.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to fetch profile');
    } finally {
      setLoading(false);
    }
  };

  const handleEditOpen = () => {
    if (profile) {
      setEditData({
        name: profile.name || '',
        phone: profile.phone || '',
        location: profile.profile?.location || '',
        requiredDate: profile.profile?.requiredDate || '',
      });
    }
    setEditOpen(true);
  };

  const handleEditClose = () => {
    setEditOpen(false);
    setError('');
    setSuccess('');
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setEditData(prev => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleUpdateProfile = async () => {
    if (!profile?.profile?.id) {
      setError('Profile ID not found');
      return;
    }

    try {
      setUpdateLoading(true);
      setError('');

      const endpoint =
        user?.role === 'DONOR'
          ? `http://localhost:8080/api/profiles/donor/${profile.profile.id}`
          : `http://localhost:8080/api/profiles/recipient/${profile.profile.id}`;

      const updatePayload = {
        name: editData.name || '',
        phone: editData.phone || '',
        location: editData.location || '',
        ...(user?.role === 'RECIPIENT' && { requiredDate: editData.requiredDate || '' }),
      };

      await axios.put(endpoint, updatePayload);
      setSuccess('Profile updated successfully');
      fetchProfile();
      handleEditClose();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update profile');
    } finally {
      setUpdateLoading(false);
    }
  };

  // Safe formatting function that handles null/undefined values
  const formatBloodGroup = (bloodGroup) => {
    if (!bloodGroup) return 'Unknown';
    return bloodGroup.replace('_', ' ');
  };

  const formatDate = (dateString) => {
    if (!dateString) return 'Unknown Date';
    return new Date(dateString).toLocaleDateString();
  };

  const handleBack = () => {
    navigate(-1); // Go back to previous page
  };

  if (loading) {
    return (
      <Container maxWidth="md" sx={{ mt: 4 }}>
        <Typography>Loading profile...</Typography>
      </Container>
    );
  }

  if (error && !profile) {
    return (
      <Container maxWidth="md" sx={{ mt: 4 }}>
        <Alert severity="error">{error}</Alert>
        <Button onClick={handleBack} startIcon={<ArrowBack />} sx={{ mt: 2 }}>
          Go Back
        </Button>
      </Container>
    );
  }

  return (
    <Container maxWidth="md" sx={{ mt: 4, mb: 4 }}>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
        <IconButton onClick={handleBack} sx={{ mr: 2 }}>
          <ArrowBack />
        </IconButton>
        <Typography variant="h4">
          Profile Details
        </Typography>
      </Box>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
      {success && <Alert severity="success" sx={{ mb: 2 }}>{success}</Alert>}

      <Paper elevation={3} sx={{ p: 3 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
          <Typography variant="h5">Profile Information</Typography>
          <Button variant="contained" onClick={handleEditOpen}>Edit Profile</Button>
        </Box>

        <Grid container spacing={3}>
          <Grid size={{ xs: 12, md: 6 }}>
            <Card variant="outlined">
              <CardContent>
                <Typography variant="h6" gutterBottom>Personal Information</Typography>

                <Box sx={{ mb: 2 }}>
                  <Typography variant="body2" color="text.secondary">Full Name</Typography>
                  <Typography variant="body1">{profile?.name || 'Unknown'}</Typography>
                </Box>

                <Box sx={{ mb: 2 }}>
                  <Typography variant="body2" color="text.secondary">Email</Typography>
                  <Typography variant="body1">{profile?.email || 'Unknown'}</Typography>
                </Box>

                <Box sx={{ mb: 2 }}>
                  <Typography variant="body2" color="text.secondary">Phone</Typography>
                  <Typography variant="body1">{profile?.phone || 'Unknown'}</Typography>
                </Box>

                <Box>
                  <Typography variant="body2" color="text.secondary">Role</Typography>
                  <Chip
                    label={profile?.role || 'Unknown'}
                    color={profile?.role === 'DONOR' ? 'primary' : 'secondary'}
                    size="small"
                  />
                </Box>
              </CardContent>
            </Card>
          </Grid>

          <Grid size={{ xs: 12, md: 6 }}>
            <Card variant="outlined">
              <CardContent>
                <Typography variant="h6" gutterBottom>
                  {profile?.role === 'DONOR' ? 'Donor Profile' : 'Recipient Profile'}
                </Typography>

                {profile?.profile ? (
                  <>
                    <Box sx={{ mb: 2 }}>
                      <Typography variant="body2" color="text.secondary">Blood Group</Typography>
                      <Chip
                        label={formatBloodGroup(profile.profile.bloodGroup)}
                        color="error"
                        size="small"
                      />
                    </Box>

                    <Box sx={{ mb: 2 }}>
                      <Typography variant="body2" color="text.secondary">Location</Typography>
                      <Typography variant="body1">{profile.profile.location || 'Unknown Location'}</Typography>
                    </Box>

                    {profile?.role === 'DONOR' ? (
                      <Box>
                        <Typography variant="body2" color="text.secondary">Last Donation Date</Typography>
                        <Typography variant="body1">
                          {profile.profile.lastDonationDate 
                            ? formatDate(profile.profile.lastDonationDate) 
                            : 'No donations yet'}
                        </Typography>
                      </Box>
                    ) : (
                      <Box>
                        <Typography variant="body2" color="text.secondary">Required Date</Typography>
                        <Typography variant="body1">
                          {profile.profile.requiredDate 
                            ? formatDate(profile.profile.requiredDate) 
                            : 'Not specified'}
                        </Typography>
                      </Box>
                    )}
                  </>
                ) : (
                  <Typography variant="body1" color="text.secondary">
                    Profile not completed. Please complete your profile.
                  </Typography>
                )}
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      </Paper>

      {/* Edit Profile Dialog */}
      <Dialog open={editOpen} onClose={handleEditClose} maxWidth="sm" fullWidth>
        <DialogTitle>Edit Profile</DialogTitle>
        <DialogContent>
          <TextField
            fullWidth
            margin="normal"
            label="Full Name"
            name="name"
            value={editData.name}
            onChange={handleInputChange}
            required
          />
          <TextField
            fullWidth
            margin="normal"
            label="Phone"
            name="phone"
            value={editData.phone}
            onChange={handleInputChange}
            required
          />
          <TextField
            fullWidth
            margin="normal"
            label="Location"
            name="location"
            value={editData.location}
            onChange={handleInputChange}
            required
          />
          {user?.role === 'RECIPIENT' && (
            <TextField
              fullWidth
              margin="normal"
              label="Required Date"
              type="date"
              name="requiredDate"
              value={editData.requiredDate}
              onChange={handleInputChange}
              InputLabelProps={{
                shrink: true,
              }}
            />
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={handleEditClose}>Cancel</Button>
          <Button 
            onClick={handleUpdateProfile} 
            variant="contained" 
            disabled={updateLoading}
          >
            {updateLoading ? 'Updating...' : 'Update'}
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
};

export default ProfileDetails;