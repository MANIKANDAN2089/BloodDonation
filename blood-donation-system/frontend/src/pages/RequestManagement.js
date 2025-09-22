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
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  CircularProgress,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
} from '@mui/material';
import { useAuth } from '../context/AuthContext';
import axios from 'axios';

const RequestManagement = () => {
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
    fetchRequests();
  }, []);

  const fetchRequests = async () => {
    try {
      setLoading(true);
      const response = await axios.get('http://localhost:8080/api/admin/donation-requests');
      setRequests(response.data);
    } catch (err) {
      setError('Failed to fetch requests');
      console.error('Error fetching requests:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleOpenDialog = (request) => {
    setSelectedRequest(request);
    setResponseNotes(request.notes || '');
    setResponseStatus(request.status || 'PENDING');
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
      
      // Log the request data for debugging
      console.log('Updating request status:', {
        id: selectedRequest.id,
        status: responseStatus.toUpperCase(),
        notes: responseNotes || ''
      });
      
      // Update request status
      const response = await axios.put(
        `http://localhost:8080/api/admin/donation-requests/${selectedRequest.id}/status`,
        { 
          status: responseStatus.toUpperCase(), 
          notes: responseNotes || '' 
        }
      );
      
      console.log('Update response:', response.data);
      setSuccess('Request status updated successfully');
      fetchRequests();
      setTimeout(() => handleCloseDialog(), 2000);
    } catch (err) {
      const errorMessage = err.response?.data?.error || err.response?.data?.message || err.message || 'Failed to update status';
      setError(`Failed to update status: ${errorMessage}`);
      console.error('Error updating request status:', err);
      console.error('Error response:', err.response?.data);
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
    const validGroups = ['A+', 'A-', 'B+', 'B-', 'O+', 'O-', 'AB+', 'AB-'];
    const formatted = bloodGroup.replace('_', '').replace('POSITIVE', '+').replace('NEGATIVE', '-');
    return validGroups.includes(formatted) ? formatted : 'A+';
  };

  const formatPhoneNumber = (phone) => {
    if (!phone) return '+91 9999999999';
    let cleanPhone = phone.replace(/\D/g, '');
    
    if (cleanPhone.startsWith('91') && cleanPhone.length === 12) {
      cleanPhone = cleanPhone.substring(2);
    } else if (cleanPhone.startsWith('0') && cleanPhone.length === 11) {
      cleanPhone = cleanPhone.substring(1);
    }
    
    if (cleanPhone.length === 10) {
      return `+91 ${cleanPhone}`;
    } else if (cleanPhone.length === 9) {
      return `+91 9${cleanPhone}`;
    }
    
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
      case 'COMPLETED':
        return 'primary';
      default:
        return 'default';
    }
  };

  const getRecipientName = (recipient) => {
    if (!recipient || !recipient.user) return 'No Name Provided';
    return recipient.user.name || 'No Name Provided';
  };

  const getDonorName = (donor) => {
    if (!donor || !donor.user) return 'Not Yet Assigned';
    return donor.user.name || 'Not Yet Assigned';
  };

  if (loading) {
    return (
      <Container maxWidth="lg" sx={{ mt: 4, display: 'flex', justifyContent: 'center' }}>
        <CircularProgress />
      </Container>
    );
  }

  return (
    <Container maxWidth="lg" sx={{ mt: 4, mb: 4 }}>
      <Typography variant="h4" gutterBottom>
        Request Management
      </Typography>
      <Typography variant="subtitle1" gutterBottom>
        Manage all donation requests in the system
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

      <Card>
        <CardContent>
          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
            <Typography variant="h6">All Requests</Typography>
            <Button variant="contained" onClick={fetchRequests}>
              Refresh
            </Button>
          </Box>

          <TableContainer component={Paper}>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Request ID</TableCell>
                  <TableCell>Recipient</TableCell>
                  <TableCell>Recipient Phone</TableCell>
                  <TableCell>Blood Group</TableCell>
                  <TableCell>Donor</TableCell>
                  <TableCell>Donor Phone</TableCell>
                  <TableCell>Request Date</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {requests.map((request) => (
                  <TableRow key={request.id}>
                    <TableCell>#{request.id}</TableCell>
                    <TableCell>{getRecipientName(request.recipient)}</TableCell>
                    <TableCell>
                      {request.recipient?.user?.phone 
                        ? formatPhoneNumber(request.recipient.user.phone) 
                        : '+91 9999999999'}
                    </TableCell>
                    <TableCell>
                      <Chip 
                        label={formatBloodGroup(request.recipient?.bloodGroup)} 
                        color="error" 
                        size="small" 
                      />
                    </TableCell>
                    <TableCell>{getDonorName(request.donor)}</TableCell>
                    <TableCell>
                      {request.donor?.user?.phone 
                        ? formatPhoneNumber(request.donor.user.phone) 
                        : 'N/A'}
                    </TableCell>
                    <TableCell>{formatDate(request.requestDate)}</TableCell>
                    <TableCell>
                      <Chip 
                        label={request.status} 
                        color={getStatusColor(request.status)} 
                        size="small" 
                      />
                    </TableCell>
                    <TableCell>
                      <Button 
                        size="small" 
                        variant="outlined" 
                        onClick={() => handleOpenDialog(request)}
                      >
                        Update
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </CardContent>
      </Card>

      <Dialog open={dialogOpen} onClose={handleCloseDialog} maxWidth="sm" fullWidth>
        <DialogTitle>Update Request Status</DialogTitle>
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

          {selectedRequest && (
            <Box sx={{ mb: 2 }}>
              <Typography variant="body1">
                <strong>Request ID:</strong> #{selectedRequest.id}
              </Typography>
              <Typography variant="body1">
                <strong>Recipient:</strong> {getRecipientName(selectedRequest.recipient)}
              </Typography>
              <Typography variant="body1">
                <strong>Donor:</strong> {getDonorName(selectedRequest.donor)}
              </Typography>
            </Box>
          )}

          <FormControl fullWidth margin="normal">
            <InputLabel>Status</InputLabel>
            <Select
              value={responseStatus}
              label="Status"
              onChange={e => setResponseStatus(e.target.value)}
            >
              <MenuItem value="PENDING">Pending</MenuItem>
              <MenuItem value="ACCEPTED">Accepted</MenuItem>
              <MenuItem value="REJECTED">Rejected</MenuItem>
              {/*<MenuItem value="COMPLETED">Completed</MenuItem> */}
            </Select>
          </FormControl>

          <TextField
            fullWidth
            margin="normal"
            label="Notes"
            multiline
            rows={3}
            value={responseNotes}
            onChange={e => setResponseNotes(e.target.value)}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseDialog}>Cancel</Button>
          <Button 
            onClick={handleUpdateStatus} 
            variant="contained" 
            disabled={updating}
          >
            {updating ? 'Updating...' : 'Update Status'}
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
};

export default RequestManagement;