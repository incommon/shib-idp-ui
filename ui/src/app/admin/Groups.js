import React, { Fragment } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { GroupsProvider } from './hoc/GroupsProvider';
import { NewGroup } from './container/NewGroup';
import { EditGroup } from './container/EditGroup';
import { GroupsList } from './container/GroupsList';
import Spinner from '../core/components/Spinner';

export function Groups() {

    return (
        <>
            <Routes>
                <Route path={`list`} element={
                    <GroupsProvider>
                        {(groups, onDelete) =>
                            <GroupsList groups={groups} onDelete={onDelete} />
                        }
                    </GroupsProvider>
                } />
                <Route path={`new`} element={
                    <GroupsProvider>
                        {(groups, onDelete, loading) =>
                            <Fragment>{ loading ? <div className="d-flex justify-content-center text-primary"><Spinner size="4x" /></div> : <NewGroup groups={groups} /> }</Fragment>
                        }
                    </GroupsProvider>
                } />
                <Route path={`:id/edit`} element={
                    <GroupsProvider>
                        {(groups, onDelete, loading) =>
                            <Fragment>{ loading ? <div className="d-flex justify-content-center text-primary"><Spinner size="4x" /></div> : <EditGroup groups={groups} /> }</Fragment>
                        }
                    </GroupsProvider>
                } />
                <Route path={``} exact element={
                    <Navigate to={`list`} />
                } />
            </Routes>
        </>
    );
}