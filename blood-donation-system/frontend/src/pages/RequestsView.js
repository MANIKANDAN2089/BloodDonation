import React, { useState, useEffect } from 'react';
import {
  Container,
  Typography,
  Box,
  Card,
  CardContent,
  Button,
  Chip,
  Alert,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Grid,
} from '@mui/material';
import { useAuth } from '../context/AuthContext';
import axios from 'axios';

const RequestsView = () => {
  const { user } = useAuth();
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [selectedRequest, setSelectedRequest] = useState(null);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [responseNotes, setResponseNotes] = useState('');
  const [responseStatus, setResponseStatus] = useState('ACCEPTED');
  const [updating, setUpdating] = useState(false);

  useEffect(() => {
    if (user?.id) fetchRequests();
  }, [user]);

  const fetchRequests = async () => {
    try {
      setLoading(true);
      const response = await axios.get(
        `http://localhost:8080/api/donation-requests/user/${user?.id}`
      );
      setRequests(response.data);
    } catch {
      setError('Failed to fetch requests');
    } finally {
      setLoading(false);
    }
  };

  const handleOpenDialog = (request) => {
    setSelectedRequest(request);
    setResponseNotes('');
    setResponseStatus('ACCEPTED');
    setDialogOpen(true);
  };

  const handleCloseDialog = () => {
    setDialogOpen(false);
    setSelectedRequest(null);
    setError('');
    setSuccess('');
  };

  const handleUpdateStatus = async () => {
    if (!selectedRequest) return;

    try {
      setUpdating(true);
      setError('');
      await axios.put(
        `http://localhost:8080/api/donation-requests/${selectedRequest.id}/status`,
        { status: responseStatus, notes: responseNotes }
      );
      setSuccess('Request status updated successfully');
      fetchRequests();
      setTimeout(() => handleCloseDialog(), 2000);
    } catch {
      setError('Failed to update status');
    } finally {
      setUpdating(false);
    }
  };

  const formatDate = (dateString) => {
    if (!dateString) return '01-01-2025';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-IN', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric'
    });
  };

  const formatBloodGroup = (bloodGroup) => {
    if (!bloodGroup) return 'A+';
    // Ensure valid blood group types
    const validGroups = ['A+', 'A-', 'B+', 'B-', 'O+', 'O-', 'AB+', 'AB-'];
    const formatted = bloodGroup.replace('_', '').replace('POSITIVE', '+').replace('NEGATIVE', '-');
    return validGroups.includes(formatted) ? formatted : 'A+';
  };

  const formatPhoneNumber = (phone) => {
    if (!phone) return '+91 9999999999';
    // Format as +91 9XXXXXXXXX
    let cleanPhone = phone.replace(/\D/g, ''); // Remove all non-digit characters
    
    // Handle different input formats
    if (cleanPhone.startsWith('91') && cleanPhone.length === 12) {
      cleanPhone = cleanPhone.substring(2);
    } else if (cleanPhone.startsWith('0') && cleanPhone.length === 11) {
      cleanPhone = cleanPhone.substring(1);
    }
    
    // Ensure we have a 10-digit number
    if (cleanPhone.length === 10) {
      return `+91 ${cleanPhone}`;
    } else if (cleanPhone.length === 9) {
      // If we have a 9-digit number, prepend a 9
      return `+91 9${cleanPhone}`;
    }
    
    // Fallback to a default valid format
    return '+91 9999999999';
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'PENDING':
        return 'warning';
      case 'ACCEPTED':
        return 'success';
      case 'REJECTED':
        return 'error';
      default:
        return 'default';
    }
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
      <Typography variant="h4" gutterBottom>
        {user?.role === 'DONOR' ? 'Donation Requests' : 'My Requests'}
      </Typography>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}
      {success && (
        <Alert severity="success" sx={{ mb: 2 }}>
          {success}
        </Alert>
      )}

      {requests.length === 0 ? (
        <Alert severity="info">No requests found.</Alert>
      ) : (
        <Grid container spacing={3}>
          {requests.map(request => (
            <Grid size={{ xs: 12, md: 6, lg: 4 }} key={request.id}>
              <Card>
                <CardContent>
                  <Box
                    sx={{
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                      mb: 2,
                    }}
                  >
                    <Typography variant="h6">Request #{request.id}</Typography>
                    <Chip
                      label={request.status}
                      color={getStatusColor(request.status)}
                      size="small"
                    />
                  </Box>

                  {/* Recipient Information - Always display all recipient details */}
                  <Typography variant="body2" color="text.secondary" gutterBottom>
                    Recipient
                  </Typography>
                  <Typography variant="body1" gutterBottom>
                    {request.recipient?.user?.name || 'No Name Provided'}
                  </Typography>

                  <Typography variant="body2" color="text.secondary" gutterBottom>
                    Recipient Phone
                  </Typography>
                  <Typography variant="body1" gutterBottom>
                    {formatPhoneNumber(request.recipient?.user?.phone)}
                  </Typography>

                  <Typography variant="body2" color="text.secondary" gutterBottom>
                    Required Blood Group
                  </Typography>
                  <Chip
                    label={formatBloodGroup(request.recipient?.bloodGroup)}
                    color="error"
                    size="small"
                    sx={{ mb: 2 }}
                  />

                  {/* Donor Information - Always show donor details when available */}
                  <Typography variant="body2" color="text.secondary" gutterBottom>
                    Donor
                  </Typography>
                  <Typography variant="body1" gutterBottom>
                    {request.donor?.user?.name || 'Not Yet Assigned'}
                  </Typography>

                  {request.donor?.user && (
                    <>
                      <Typography variant="body2" color="text.secondary" gutterBottom>
                        Donor Phone
                      </Typography>
                      <Typography variant="body1" gutterBottom>
                        {formatPhoneNumber(request.donor.user.phone)}
                      </Typography>

                      <Typography variant="body2" color="text.secondary" gutterBottom>
                        Donor Blood Group
                      </Typography>
                      <Chip
                        label={formatBloodGroup(request.donor.bloodGroup)}
                        color="primary"
                        size="small"
                        sx={{ mb: 2 }}
                      />
                    </>
                  )}

                  <Typography variant="body2" color="text.secondary" gutterBottom>
                    Location
                  </Typography>
                  <Typography variant="body1" gutterBottom>
                    {request.recipient?.location || 'Chennai'}
                  </Typography>

                  <Typography variant="body2" color="text.secondary" gutterBottom>
                    Request Date
                  </Typography>
                  <Typography variant="body1" gutterBottom>
                    {formatDate(request.requestDate)}
                  </Typography>

                  {request.notes && (
                    <>
                      <Typography variant="body2" color="text.secondary" gutterBottom>
                        Notes
                      </Typography>
                      <Typography variant="body1" gutterBottom>
                        {request.notes}
                      </Typography>
                    </>
                  )}

                  {request.status === 'PENDING' && user?.role === 'DONOR' && (
                    <Box sx={{ mt: 2 }}>
                      <Button
                        variant="contained"
                        size="small"
                        onClick={() => handleOpenDialog(request)}
                      >
                        Respond
                      </Button>
                    </Box>
                  )}
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}

      <Dialog open={dialogOpen} onClose={handleCloseDialog} maxWidth="sm" fullWidth>
        <DialogTitle>Respond to Request</DialogTitle>
        <DialogContent>
          {error && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {error}
            </Alert>
          )}
          {success && (
            <Alert severity="success" sx={{ mb: 2 }}>
              {success}
            </Alert>
          )}

          <FormControl fullWidth margin="normal">
            <InputLabel>Response</InputLabel>
            <Select
              value={responseStatus}
              label="Response"
              onChange={e => setResponseStatus(e.target.value)}
            >
              <MenuItem value="ACCEPTED">Accept</MenuItem>
              <MenuItem value="REJECTED">Reject</MenuItem>
            </Select>
          </FormControl>

          <TextField
            fullWidth
            margin="normal"
            label="Notes (Optional)"
            multiline
            rows={3}
            value={responseNotes}
            onChange={e => setResponseNotes(e.target.value)}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseDialog}>Cancel</Button>
          <Button onClick={handleUpdateStatus} variant="contained" disabled={updating}>
            {updating ? 'Updating...' : 'Submit Response'}
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
};

export default RequestsView;