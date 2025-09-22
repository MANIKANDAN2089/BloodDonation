import React, { useState, useEffect } from 'react';
import {
  Container,
  Paper,
  Typography,
  Box,
  Card,
  CardContent,
  Button,
  Alert,
  Chip,
  Grid,
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
} from '@mui/material';
import { ArrowBack } from '@mui/icons-material';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';

const RequestsDetails = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [createDialogOpen, setCreateDialogOpen] = useState(false);
  const [newRequest, setNewRequest] = useState({
    location: '',
    notes: '',
  });

  useEffect(() => {
    fetchRequests();
  }, []);

  const fetchRequests = async () => {
    try {
      setLoading(true);
      setError(''); // Clear previous errors
      let endpoint = '';
      
      if (user?.role === 'DONOR') {
        // For donors, show available requests they can accept (without assigned donor)
        endpoint = 'http://localhost:8080/api/donation-requests/available';
      } else if (user?.role === 'RECIPIENT') {
        // For recipients, show their own requests
        endpoint = `http://localhost:8080/api/donation-requests/user/${user.id}`;
      } else {
        // For admin, show all requests
        endpoint = 'http://localhost:8080/api/donation-requests';
      }
      
      console.log('Fetching requests from:', endpoint);
      const response = await axios.get(endpoint);
      console.log('Requests response:', response.data);
      
      if (Array.isArray(response.data)) {
        setRequests(response.data);
      } else {
        console.error('Invalid response format:', response.data);
        setError('Invalid response format from server');
        setRequests([]);
      }
    } catch (err) {
      console.error('Fetch requests error:', err);
      
      if (err.response?.status === 404) {
        // No requests found is not really an error
        setRequests([]);
      } else if (err.response?.status === 500) {
        setError('Server error. Please check if the backend is running.');
      } else {
        setError(err.response?.data?.error || err.response?.data?.message || 'Failed to fetch requests');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleBack = () => {
    navigate(-1);
  };

  const handleAcceptRequest = async (requestId) => {
    try {
      // First get user's donor profile
      const profileResponse = await axios.get(`http://localhost:8080/api/profiles/user/${user?.id}`);
      const profileData = profileResponse.data;
      
      console.log('Donor profile response:', profileData);
      
      if (!profileData.profile) {
        setError('Donor profile not found. Please complete your profile first by going to Profile section and filling in your blood group and location.');
        return;
      }
      
      // Accept the request using the new endpoint
      const acceptResponse = await axios.put(`http://localhost:8080/api/donation-requests/${requestId}/accept`, {
        donorProfileId: profileData.profile.id,
        notes: `Request accepted by donor: ${profileData.name || 'Unknown Donor'}`
      });
      
      console.log('Accept response:', acceptResponse.data);
      
      setSuccess('Request accepted successfully! The donation has been recorded.');
      fetchRequests();
    } catch (err) {
      console.error('Accept request error:', err);
      
      if (err.response?.status === 400) {
        setError(err.response?.data?.error || 'Unable to accept request. Please check your profile or blood compatibility.');
      } else {
        setError(err.response?.data?.error || 'Failed to accept request. Please try again.');
      }
    }
  };

  const handleCreateRequest = async () => {
    try {
      setError(''); // Clear previous errors
      setSuccess(''); // Clear previous success messages
      
      // Validate form inputs
      if (!newRequest.location.trim()) {
        setError('Location is required');
        return;
      }
      
      // First, we need to get the user's profile to get the recipient profile ID
      const profileResponse = await axios.get(`http://localhost:8080/api/profiles/user/${user?.id}`);
      const profileData = profileResponse.data;
      
      console.log('Profile response:', profileData);
      
      if (!profileData.profile) {
        setError('Recipient profile not found. Please complete your profile first by going to Profile section and filling in your blood group and location.');
        return;
      }
      
      // Create request with all recipient details from profile
      const requestData = {
        recipientId: profileData.profile.id,
        notes: `Blood request from ${profileData.name || 'Unknown Recipient'} - Location: ${newRequest.location}. ${newRequest.notes || ''}`
      };
      
      console.log('Creating request with data:', requestData);
      const response = await axios.post('http://localhost:8080/api/donation-requests', requestData);
      console.log('Request creation response:', response.data);
      
      setSuccess('Request created successfully! Donors will be able to see and accept your request.');
      setCreateDialogOpen(false);
      setNewRequest({
        location: '',
        notes: '',
      });
      fetchRequests();
    } catch (err) {
      console.error('Create request error:', err);
      console.error('Error response:', err.response?.data);
      
      if (err.response?.status === 400) {
        setError(err.response?.data?.error || err.response?.data?.message || 'Please complete your profile first before creating a request.');
      } else if (err.response?.status === 500) {
        setError('Server error occurred. Please check your profile information and try again. If the problem persists, contact support.');
      } else {
        setError(err.response?.data?.error || err.response?.data?.message || 'Failed to create request. Please try again.');
      }
    }
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'PENDING': return 'warning';
      case 'ACCEPTED': return 'success';
      case 'REJECTED': return 'error';
      default: return 'default';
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

  if (loading) {
    return (
      <Container maxWidth="lg" sx={{ mt: 4 }}>
        <Typography>Loading requests...</Typography>
      </Container>
    );
  }

  return (
    <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
        <IconButton onClick={handleBack} sx={{ mr: 2 }}>
          <ArrowBack />
        </IconButton>
        <Typography variant="h4">
          {user?.role === 'DONOR' ? 'Available Requests' : 
           user?.role === 'RECIPIENT' ? 'My Requests' : 'All Requests'}
        </Typography>
        {user?.role === 'RECIPIENT' && (
          <Button 
            variant="contained" 
            sx={{ ml: 'auto' }}
            onClick={() => setCreateDialogOpen(true)}
          >
            Create Request
          </Button>
        )}
      </Box>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
      {success && <Alert severity="success" sx={{ mb: 2 }}>{success}</Alert>}

      {requests.length === 0 ? (
        <Paper sx={{ p: 4, textAlign: 'center' }}>
          <Typography variant="h6" color="text.secondary">
            No requests found
          </Typography>
        </Paper>
      ) : (
        <Grid container spacing={3}>
          {requests.map((request) => (
            <Grid size={{ xs: 12, md: 6, lg: 4 }} key={request.id} sx={{ display: 'flex' }}>
              <Card variant="outlined" sx={{ height: '100%', width: '100%' }}>
                <CardContent>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
                    <Chip 
                      label={formatBloodGroup(request.recipient?.bloodGroup)} 
                      color="error" 
                      size="small" 
                    />
                    <Chip 
                      label={request.status || 'Unknown'} 
                      color={getStatusColor(request.status)} 
                      size="small" 
                    />
                  </Box>

                  <Box sx={{ mb: 2 }}>
                    <Typography variant="body2" color="text.secondary">Location</Typography>
                    <Typography variant="body1">{request.recipient?.location || 'Unknown Location'}</Typography>
                  </Box>

                  <Box sx={{ mb: 2 }}>
                    <Typography variant="body2" color="text.secondary">Request Date</Typography>
                    <Typography variant="body1">{formatDate(request.requestDate)}</Typography>
                  </Box>

                  {request.responseDate && (
                    <Box sx={{ mb: 2 }}>
                      <Typography variant="body2" color="text.secondary">Response Date</Typography>
                      <Typography variant="body1">{formatDate(request.responseDate)}</Typography>
                    </Box>
                  )}

                  <Box sx={{ mb: 2 }}>
                    <Typography variant="body2" color="text.secondary">Recipient</Typography>
                    <Typography variant="body1">
                      {request.recipient?.user?.name || 'Unknown Recipient'}
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                      {request.recipient?.user?.phone || 'No Phone'}
                    </Typography>
                  </Box>

                  {request.donor && (
                    <Box sx={{ mb: 2 }}>
                      <Typography variant="h6" color="success.main" gutterBottom>✅ Accepted by Donor</Typography>
                      <Typography variant="body2" color="text.secondary">Donor Name</Typography>
                      <Typography variant="body1">
                        {request.donor.user?.name || 'Unknown Donor'}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">Phone</Typography>
                      <Typography variant="body1">
                        {request.donor.user?.phone || 'No Phone'}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">Blood Type</Typography>
                      <Chip 
                        label={formatBloodGroup(request.donor.bloodGroup)} 
                        color="success" 
                        size="small" 
                      />
                      <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>Location</Typography>
                      <Typography variant="body1">{request.donor.location || 'Unknown Location'}</Typography>
                    </Box>
                  )}

                  {request.notes && (
                    <Box sx={{ mb: 2 }}>
                      <Typography variant="body2" color="text.secondary">Notes</Typography>
                      <Typography variant="body1">{request.notes}</Typography>
                    </Box>
                  )}

                  <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    {user?.role === 'DONOR' && request.status === 'PENDING' && !request.donor && (
                      <Button 
                        variant="contained" 
                        size="small"
                        onClick={() => handleAcceptRequest(request.id)}
                      >
                        Accept Request
                      </Button>
                    )}
                    
                    {user?.role === 'RECIPIENT' && request.status === 'ACCEPTED' && request.donor && (
                      <Typography variant="body2" color="success.main" sx={{ fontWeight: 'bold' }}>
                        🎉 Your request has been accepted! Contact the donor to coordinate.
                      </Typography>
                    )}
                  </Box>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}

      {/* Create Request Dialog */}
      <Dialog 
        open={createDialogOpen} 
        onClose={() => setCreateDialogOpen(false)} 
        maxWidth="sm" 
        fullWidth
        aria-labelledby="create-request-dialog-title"
        aria-describedby="create-request-dialog-description"
      >
        <DialogTitle id="create-request-dialog-title">Create New Blood Request</DialogTitle>
        <DialogContent>
          <Typography 
            id="create-request-dialog-description"
            variant="body2" 
            color="text.secondary" 
            sx={{ mb: 2 }}
          >
            Create a request for blood donation. Donors will be able to see and accept your request.
          </Typography>
          
          <TextField
            fullWidth
            margin="normal"
            label="Location"
            value={newRequest.location}
            onChange={(e) => setNewRequest(prev => ({ ...prev, location: e.target.value }))}
            helperText="Where should the donation take place?"
            required
            aria-label="Location where donation should take place"
          />

          <TextField
            fullWidth
            margin="normal"
            label="Additional Notes"
            multiline
            rows={3}
            value={newRequest.notes}
            onChange={(e) => setNewRequest(prev => ({ ...prev, notes: e.target.value }))}
            helperText="Any additional information for potential donors (optional)"
            aria-label="Additional notes for donors"
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCreateDialogOpen(false)}>Cancel</Button>
          <Button onClick={handleCreateRequest} variant="contained">Create</Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
};

export default RequestsDetails;