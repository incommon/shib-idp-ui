import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { RolesProvider } from './hoc/RolesProvider';
import { NewRole } from './container/NewRole';
import { EditRole } from './container/EditRole';
import { RoleList } from './container/RoleList';

export function Roles() {
    return (
        <>
            <Routes>
                <Route path={`list`} element={
                    <RolesProvider>
                        {(roles, onDelete) =>
                            <RoleList roles={roles} onDelete={onDelete} />
                        }
                    </RolesProvider>
                } />
                <Route path={`new`} element={
                    <NewRole />
                } />
                <Route path={`:id/edit`} element={
                    <EditRole />
                } />
                <Route path={``} exact element={ 
                    <Navigate to={`list`} />
                } />
            </Routes>
        </>
    );
}