import React from 'react';

import Nav from 'react-bootstrap/Nav';
import { Outlet } from 'react-router-dom';
import { NavLink } from 'react-router-dom';

import Translate from '../../i18n/components/translate';

import { useCurrentUserLoading, useIsAdmin, useIsApprover } from '../../core/user/UserContext';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faSpinner } from '@fortawesome/free-solid-svg-icons';
import Badge from 'react-bootstrap/Badge';
import { useGetNewUsersQuery } from '../../store/user/UserSlice';
import { useGetDisabledSourcesQuery, useGetUnapprovedSourcesQuery } from '../../store/metadata/SourceSlice';
import { useGetDisabledRegistrationsQuery, useGetUnapprovedRegistrationsQuery } from '../../store/dynamic-registration/DynamicRegistrationSlice';

export function Dashboard () {

    const isAdmin = useIsAdmin();
    const isApprover = useIsApprover();

    const loadingUser = useCurrentUserLoading();

    const [actions, setActions] = React.useState(0);

    const {data: users = []} = useGetNewUsersQuery();
    const {data: disabledSources = []} = useGetDisabledSourcesQuery();
    const {data: unApprovedSources = []} = useGetUnapprovedSourcesQuery();
    const {data: unApprovedRegistrations = []} = useGetUnapprovedRegistrationsQuery();
    const {data: disabledRegistrations = []} = useGetDisabledRegistrationsQuery();

    React.useEffect(() => {
        const count = 
            (users?.length || 0) +
            (disabledSources?.length || 0) +
            (unApprovedRegistrations?.length || 0) +
            (unApprovedSources?.length || 0) +
            (disabledRegistrations?.length || 0);
        setActions(count);
    }, [users, disabledSources, unApprovedSources, disabledRegistrations, unApprovedRegistrations]);

    return (
        <div className="container-fluid p-3" role="navigation">
            {loadingUser ?
            <div className="d-flex justify-content-center text-primary mt-5">
                <FontAwesomeIcon icon={faSpinner} spin={true} pulse={true} size="3x" />
            </div>
            :
            <React.Fragment>
                <Nav variant="tabs">
                    <Nav.Item>
                        <NavLink className="nav-link" to={`metadata/manager/resolvers`}>
                            <Translate value="label.metadata-sources">Metadata Sources</Translate>
                        </NavLink>
                    </Nav.Item>
                    {isAdmin &&
                        <Nav.Item>
                            <NavLink className="nav-link" to={`metadata/manager/providers`}>
                                <Translate value="label.metadata-providers">Metadata Providers</Translate>
                            </NavLink>
                        </Nav.Item>
                    }
                    <Nav.Item>
                        <NavLink className="nav-link" to={`dynamic-registration`}>
                            <Translate value="label.dynamic-registrations">Dynamic Registration</Translate>
                        </NavLink>
                    </Nav.Item>
                    {isAdmin &&
                    <>
                        <Nav.Item>
                            <NavLink className="nav-link" to={`admin/management`}>
                                <Translate value="label.admin">Admin</Translate>
                            </NavLink>
                        </Nav.Item>
                    </>
                    }
                    {isApprover && 
                    <Nav.Item>
                        <NavLink className="nav-link d-flex align-items-center" to={`admin/actions`}>
                            <Translate value="label.action-required">Action Required</Translate>
                            <Badge pill bg="danger" className="ms-1">{actions}</Badge>
                        </NavLink>
                    </Nav.Item>
                    }
                </Nav>
                <Outlet />
            </React.Fragment>
            }
        </div>
    );
}
export default Dashboard;