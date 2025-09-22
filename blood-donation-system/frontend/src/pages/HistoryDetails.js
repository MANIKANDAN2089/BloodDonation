import React, { useState, useEffect } from 'react';
import {
  Container,
  Paper,
  Typography,
  Box,
  Card,
  CardContent,
  Alert,
  Chip,
  Grid,
  IconButton,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
} from '@mui/material';
import { ArrowBack } from '@mui/icons-material';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';

const HistoryDetails = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [requests, setRequests] = useState([]);
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchRequests();
    fetchSummary();
  }, []);

  const fetchRequests = async () => {
    try {
      setLoading(true);
      let endpoint = '';
      
      // Fetch requests based on user role
      if (user?.role === 'DONOR') {
        endpoint = `http://localhost:8080/api/donation-requests/user/${user?.id}/donor`;
      } else if (user?.role === 'RECIPIENT') {
        endpoint = `http://localhost:8080/api/donation-requests/user/${user?.id}`;
      } else {
        // For admin, show all requests
        endpoint = 'http://localhost:8080/api/donation-requests';
      }
      
      console.log('Fetching requests from:', endpoint);
      const response = await axios.get(endpoint);
      setRequests(response.data);
    } catch (err) {
      console.error('Fetch requests error:', err);
      setError(err.response?.data?.message || 'Failed to fetch requests');
    } finally {
      setLoading(false);
    }
  };

  const fetchSummary = async () => {
    try {
      const response = await axios.get('http://localhost:8080/api/history/stats/summary');
      setSummary(response.data);
    } catch (err) {
      console.error('Failed to fetch summary:', err);
    }
  };

  const handleBack = () => {
    navigate(-1);
  };

  // Format blood group to display properly
  const formatBloodGroup = (bloodGroup) => {
    if (!bloodGroup) return 'A+';
    // Ensure valid blood group types
    const validGroups = ['A+', 'A-', 'B+', 'B-', 'O+', 'O-', 'AB+', 'AB-'];
    const formatted = bloodGroup.toString().replace('_', '').replace('POSITIVE', '+').replace('NEGATIVE', '-');
    return validGroups.includes(formatted) ? formatted : 'A+';
  };

  // Format date to Indian format
  const formatDate = (dateString) => {
    if (!dateString) return '01-01-2025';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-IN', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric'
    });
  };

  // Get donor name - either actual name or clear indication when not assigned
  const getDonorName = (donor) => {
    if (donor && donor.user && donor.user.name) {
      return donor.user.name;
    }
    return 'Not Yet Assigned';
  };

  // Get recipient name - should always be a valid name
  const getRecipientName = (recipient) => {
    if (recipient && recipient.user && recipient.user.name) {
      return recipient.user.name;
    }
    return 'No Name Provided';
  };

  // Get status color
  const getStatusColor = (status) => {
    switch (status) {
      case 'ACCEPTED':
        return 'success';
      case 'PENDING':
        return 'warning';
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
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
        <IconButton onClick={handleBack} sx={{ mr: 2 }}>
          <ArrowBack />
        </IconButton>
        <Typography variant="h4">
          Donation Requests
        </Typography>
      </Box>

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

      {/* Summary Cards */}
      {summary && (
        <Grid container spacing={3} sx={{ mb: 4 }}>
          <Grid size={{ xs: 12, sm: 6, md: 6 }}>
            <Card>
              <CardContent sx={{ textAlign: 'center' }}>
                <Typography variant="h4" color="primary">
                  {summary.totalHistoryEntries || 0}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Total Requests
                </Typography>
              </CardContent>
            </Card>
          </Grid>

          <Grid size={{ xs: 12, sm: 6, md: 6 }}>
            <Card>
              <CardContent sx={{ textAlign: 'center' }}>
                <Typography variant="h4" color="success.main">
                  {summary.completedDonations || 0}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  Completed Donations
                </Typography>
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      )}

      {/* Requests Table - One entry per request with current status */}
      <Paper sx={{ mb: 4 }}>
        <Box sx={{ p: 2 }}>
          <Typography variant="h6" gutterBottom>
            Donation Requests
          </Typography>
        </Box>
        
        {requests.length === 0 ? (
          <Box sx={{ p: 4, textAlign: 'center' }}>
            <Typography variant="body1" color="text.secondary">
              No requests found
            </Typography>
          </Box>
        ) : (
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Date</TableCell>
                  <TableCell>Recipient Name</TableCell>
                  <TableCell>Required Blood Group</TableCell>
                  <TableCell>Donor Name</TableCell>
                  <TableCell>Status</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {requests.map((request) => (
                  <TableRow key={request.id}>
                    <TableCell>{formatDate(request.requestDate)}</TableCell>
                    <TableCell>
                      <Typography variant="body2">
                        {getRecipientName(request.recipient)}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Chip 
                        label={formatBloodGroup(request.recipient?.bloodGroup)} 
                        color="error" 
                        size="small" 
                      />
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2">
                        {getDonorName(request.donor)}
                      </Typography>
                    </TableCell>
                    <TableCell>
                      <Chip 
                        label={request.status} 
                        color={getStatusColor(request.status)} 
                        size="small" 
                      />
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        )}
      </Paper>
    </Container>
  );
};

export default HistoryDetails;