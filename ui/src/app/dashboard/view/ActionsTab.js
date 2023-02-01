import React from 'react';
import Container from 'react-bootstrap/Container';
import Row from 'react-bootstrap/Row';
import Col from 'react-bootstrap/Col';
import Badge from 'react-bootstrap/Badge';
import Nav from 'react-bootstrap/Nav';
import { NavLink, Outlet } from 'react-router-dom';


import Translate from '../../i18n/components/translate';

import { useGetNewUsersQuery } from '../../store/user/UserSlice';
import { useGetDisabledSourcesQuery, useGetUnapprovedSourcesQuery } from '../../store/metadata/SourceSlice';

import {
    useGetDisabledRegistrationsQuery,
    useGetUnapprovedRegistrationsQuery
} from '../../store/dynamic-registration/DynamicRegistrationSlice';
import { useIsAdmin, useIsApprover } from '../../core/user/UserContext';

export function ActionsTab() {

    const {data: users, isError: usersError} = useGetNewUsersQuery();
    const {data: disabledSources, isError: enableSourcesError} = useGetDisabledSourcesQuery();
    const {data: unApprovedSources, isError: approveSourcesError} = useGetUnapprovedSourcesQuery();
    const {data: unApprovedRegistrations, isError: approveRegistrationsError } = useGetUnapprovedRegistrationsQuery();
    const {data: disabledRegistrations, isError: enableRegistrationsError } = useGetDisabledRegistrationsQuery();

    const isAdmin = useIsAdmin();
    const isApprover = useIsApprover();

    React.useEffect(() => setState((s) => ({ ...s, users: users && !usersError })), [users, usersError]);
    React.useEffect(() => setState((s) => ({ ...s, enableSources: disabledSources && !enableSourcesError })), [disabledSources, enableSourcesError]);
    React.useEffect(() => setState((s) => ({ ...s, enableRegistrations: disabledRegistrations && !enableRegistrationsError })), [disabledRegistrations, enableRegistrationsError]);
    React.useEffect(() => setState((s) => ({ ...s, approveSources: unApprovedSources && !approveSourcesError })), [unApprovedSources, approveSourcesError]);
    React.useEffect(() => setState((s) => ({ ...s, approveRegistrations: unApprovedRegistrations && !approveRegistrationsError })), [unApprovedRegistrations, approveRegistrationsError]);

    const [state, setState] = React.useState({
        users: false,
        enableSources: false,
        enableRegistrations: false,
        approveSources: false,
        approveRegistrations: false
    });

    return (
        <>
            <section className="section">
                <div className="section-body border border-top-0 border-primary">
                    <div className="section-header bg-primary p-2 text-light">
                        <div className="row justify-content-between">
                            <div className="col-12">
                                <span className="lead">Actions Required<Translate value=""></Translate></span>
                            </div>
                        </div>
                    </div>
                    <Container fluid className="p-3">
                        <Row>
                            <Col xxl={3} xl={4}>
                                <Nav variant="pills"
                                    activeKey="/home"
                                    className="flex-column"
                                    >
                                    {state.enableSources && 
                                    <Nav.Item>
                                        <NavLink className="nav-link" to={`enable-sources`} id="enable-btn">
                                            <Translate value="label.enable-metadata-sources">Enable Metadata Sources</Translate>
                                            { disabledSources?.length ? <Badge pill bg="danger" className="ms-1">{disabledSources?.length}</Badge> : '' }
                                        </NavLink>
                                    </Nav.Item>
                                    }
                                    {isApprover && state.approveSources &&
                                    <Nav.Item>
                                        <NavLink className="nav-link" to={`approve-sources`}  id="approve-btn">
                                            <Translate value="label.approve-metadata-sources">Approve Metadata Sources</Translate>
                                            { unApprovedSources?.length ? <Badge pill bg="danger" className="ms-1">{unApprovedSources?.length}</Badge> : '' }
                                        </NavLink>
                                    </Nav.Item>
                                    }
                                    {state.enableRegistrations && 
                                    <Nav.Item>
                                        <NavLink className="nav-link" to={`enable-registrations`} id="enable-dr-btn">
                                            <Translate value="label.enable-dynamic-registrations">Enable Dynamic Registrations</Translate>
                                            { disabledRegistrations?.length ? <Badge pill bg="danger" className="ms-1">{disabledRegistrations?.length}</Badge> : '' }
                                        </NavLink>
                                    </Nav.Item>
                                    }
                                    {isApprover && state.approveRegistrations &&
                                    <Nav.Item>
                                        <NavLink className="nav-link" to={`approve-registrations`}  id="approve-dr-btn">
                                            <Translate value="label.approve-dynamic-registrations">Approve Dynamic Registrations</Translate>
                                            { unApprovedRegistrations?.length ? <Badge pill bg="danger" className="ms-1">{unApprovedRegistrations?.length}</Badge> : '' }
                                        </NavLink>
                                    </Nav.Item>
                                    }
                                    {isAdmin && state.users &&
                                    <Nav.Item>
                                        <NavLink className="nav-link" to={`useraccess`} id="user-access-btn">
                                            <Translate value="label.user-access-request">User Access Request</Translate>
                                            { users?.length ? <Badge pill bg="danger" className="ms-1">{users?.length}</Badge> : '' }
                                        </NavLink>
                                    </Nav.Item>
                                    }
                                </Nav>
                            </Col>
                            <Col className="border-start">
                                <Outlet />
                            </Col>
                        </Row>
                    </Container>
                </div>
            </section>
        </>

    );
}

export default ActionsTab;