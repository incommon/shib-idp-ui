import React from 'react';
import { Navigate } from 'react-router-dom';
import { isUndefined } from 'lodash';
import { useCurrentUser, useIsAdmin } from '../user/UserContext';

export function ProtectRoute({ children, redirectTo, ...rest }) {
    const user = useCurrentUser();
    const isAdmin = useIsAdmin();

    if (isUndefined(user?.role)) {
        return <></>
    }
    return isAdmin ? children : <Navigate to={redirectTo} />;
}
