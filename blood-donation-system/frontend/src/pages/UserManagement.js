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
} from '@mui/material';
import { useAuth } from '../context/AuthContext';
import axios from 'axios';

const UserManagement = () => {
  const { user } = useAuth();
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchUsers();
  }, []);

  const fetchUsers = async () => {
    try {
      setLoading(true);
      const response = await axios.get('http://localhost:8080/api/admin/users-with-profiles');
      setUsers(response.data);
    } catch (err) {
      setError('Failed to fetch users');
      console.error('Error fetching users:', err);
    } finally {
      setLoading(false);
    }
  };

  const formatBloodGroup = (bloodGroup) => {
    if (!bloodGroup) return 'A+';
    return bloodGroup.replace('_', '').replace('POSITIVE', '+').replace('NEGATIVE', '-');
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
        User Management
      </Typography>
      <Typography variant="subtitle1" gutterBottom>
        Manage all registered users in the system
      </Typography>

      {error && (
        <Alert severity="error" sx={{ mb: 2 }}>
          {error}
        </Alert>
      )}

      <Card>
        <CardContent>
          <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
            <Typography variant="h6">All Users</Typography>
            <Button variant="contained" onClick={fetchUsers}>
              Refresh
            </Button>
          </Box>

          <TableContainer component={Paper}>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Name</TableCell>
                  <TableCell>Email</TableCell>
                  <TableCell>Phone</TableCell>
                  <TableCell>Role</TableCell>
                  <TableCell>Blood Group</TableCell>
                  <TableCell>Location</TableCell>
                  <TableCell>Last Donation</TableCell>
                  <TableCell>Required Date</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {users.map((userData) => (
                  <TableRow key={userData.user.id}>
                    <TableCell>{userData.user.name}</TableCell>
                    <TableCell>{userData.user.email}</TableCell>
                    <TableCell>{formatPhoneNumber(userData.user.phone)}</TableCell>
                    <TableCell>
                      <Chip 
                        label={userData.user.role} 
                        color={userData.user.role === 'DONOR' ? 'primary' : 'secondary'} 
                        size="small" 
                      />
                    </TableCell>
                    <TableCell>
                      <Chip 
                        label={formatBloodGroup(userData.profile?.bloodGroup)} 
                        color="error" 
                        size="small" 
                      />
                    </TableCell>
                    <TableCell>{userData.profile?.location || 'N/A'}</TableCell>
                    <TableCell>
                      {userData.profile?.lastDonationDate 
                        ? formatDate(userData.profile.lastDonationDate) 
                        : 'N/A'}
                    </TableCell>
                    <TableCell>
                      {userData.profile?.requiredDate 
                        ? formatDate(userData.profile.requiredDate) 
                        : 'N/A'}
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </CardContent>
      </Card>
    </Container>
  );
};

export default UserManagement;