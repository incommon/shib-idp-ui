import React from 'react';
import UserActions from '../../admin/container/UserActions';
import { ProtectRoute } from '../../core/components/ProtectRoute';
import Spinner from '../../core/components/Spinner';
import { useGetNewUsersQuery } from '../../store/user/UserSlice';

export function UserAccess () {

    const {data: users, isFetching: loadingUsers} = useGetNewUsersQuery();

    return (
        <ProtectRoute redirectTo="/dashboard">
            <UserActions users={users}>
                {loadingUsers && <div className="d-flex justify-content-center text-primary"><Spinner size="4x" /></div> }
            </UserActions>
        </ProtectRoute>
    );
}