import { createBrowserRouter, Navigate, Outlet } from "react-router-dom";
import { BASE_PATH } from "./App.constant";
import { Root } from "./App.root";
import Dashboard from "./dashboard/view/Dashboard";
import { SourcesTab } from "./dashboard/view/SourcesTab";
import { Metadata } from './metadata/Metadata';
import { Attribute } from './metadata/Attribute';
import { NewSource } from './metadata/new/NewSource';
import { NewProvider } from './metadata/new/NewProvider';
import { Filter } from './metadata/Filter';
import { Roles } from './admin/Roles';
import { Groups } from './admin/Groups';
import { ProtectRoute } from './core/components/ProtectRoute';
import { DynamicRegistration } from './dynamic-registration/DynamicRegistration';
import Spinner from './core/components/Spinner';
import { ProvidersTab } from "./dashboard/view/ProvidersTab";
import AdminTab from "./dashboard/view/AdminTab";
import ActionsTab from "./dashboard/view/ActionsTab";
import { DynamicRegistrationsTab } from "./dashboard/view/DynamicRegistrationsTab";
import { ApproveSources } from "./dashboard/view/ApproveSources";
import { EnableSources } from "./dashboard/view/EnableSources";
import { ApproveRegistrations } from "./dashboard/view/ApproveRegistrations";
import { EnableRegistrations } from "./dashboard/view/EnableRegistrations";
import { UserAccess } from "./dashboard/view/UserAccess";

import { MetadataOptions } from './metadata/view/MetadataOptions';
import { MetadataDetail } from './metadata/component/MetadataDetail';
import { MetadataHistory } from './metadata/view/MetadataHistory';

import { MetadataXml } from './metadata/view/MetadataXml';
import { MetadataComparison } from './metadata/view/MetadataComparison';
import { MetadataVersion } from './metadata/view/MetadataVersion';
import { MetadataEdit } from './metadata/view/MetadataEdit';
import { MetadataRestore } from './metadata/view/MetadataRestore';
import { MetadataConfirmRestore } from './metadata/view/MetadataConfirmRestore';

import { MetadataSchema } from './metadata/hoc/MetadataSchema';
import { MetadataWizard } from './metadata/view/MetadataWizard';
import { MetadataCopy } from './metadata/view/MetadataCopy';
import { MetadataUpload } from './metadata/view/MetadataUpload';
import { MetadataSourceProtocolSelector } from './metadata/wizard/MetadataSourceProtocolSelector';
import { GroupsProvider } from "./admin/hoc/GroupsProvider";
import { GroupsList } from "./admin/container/GroupsList";
import { Fragment } from "react";
import { NewGroup } from "./admin/container/NewGroup";
import { EditGroup } from "./admin/container/EditGroup";

import { ConfigurationsProvider } from './admin/hoc/ConfigurationsProvider';
import { ConfigurationList } from './admin/container/ConfigurationList';
import { NewConfiguration } from './admin/container/NewConfiguration';
import { EditConfiguration } from './admin/container/EditConfiguration';
import { EditRole } from "./admin/container/EditRole";
import { RolesProvider } from "./admin/hoc/RolesProvider";
import { RoleList } from "./admin/container/RoleList";
import { NewRole } from "./admin/container/NewRole";
import { DynamicRegistrationCreate } from "./dynamic-registration/view/DynamicRegistrationCreate";
import { DynamicRegistrationDetail } from "./dynamic-registration/view/DynamicRegistrationDetail";
import { DynamicRegistrationEdit } from "./dynamic-registration/view/DynamicRegistrationEdit";
import { MetadataAttributes } from "./metadata/hoc/MetadataAttributes";
import { MetadataAttributeList } from "./metadata/view/MetadataAttributeList";
import { NewAttribute } from "./metadata/new/NewAttribute";
import { MetadataAttributeEdit } from "./metadata/view/MetadataAttributeEdit";
import { MetadataAttributeBundles } from "./metadata/view/MetadataAttributeBundles";
import { NewBundle } from "./metadata/new/NewBundle";
import { MetadataAttributeBundleEdit } from "./metadata/view/MetadataAttributeBundleEdit";
import { NewFilter } from "./metadata/new/NewFilter";
import MetadataFilterSelector from "./metadata/hoc/MetadataFilterSelector";
import { EditFilter } from "./metadata/view/EditFilter";
import MetadataSelector from "./metadata/hoc/MetadataSelector";
import { MetadataFilterList } from "./metadata/editor/MetadataFilterList";
import { Error } from './core/Error';

export const router = createBrowserRouter([
    {
        path: `/index.html`,
        element: <Navigate to="/" replace />
    },
    {
        element: <Root />,
        errorElement: <Error />,
        children: [
            {
                element: <Outlet />,
                children: [
                    {
                        index: true,
                        element: <Navigate to="/dashboard" replace />
                    },
                    {
                        path: `/dashboard`,
                        element: <Dashboard />,
                        children: [
                            {
                                path: `metadata/manager/resolvers`,
                                element: <SourcesTab />,
                            },
                            {
                                path: `metadata/manager/providers`,
                                element: <ProvidersTab />,
                            },
                            {
                                path: `dynamic-registration`,
                                element: <DynamicRegistrationsTab />,
                            },
                            {
                                path: `admin/actions`,
                                element: <ActionsTab />,
                                children: [
                                    {
                                        index: true,
                                        element: <Navigate to="approve-sources" replace />
                                    },
                                    {
                                        path: `approve-sources`,
                                        element: <ApproveSources />
                                    },
                                    {
                                        path: `approve-registrations`,
                                        element: <ApproveRegistrations />
                                    },
                                    {
                                        path: `enable-sources`,
                                        element: <EnableSources />
                                    },
                                    {
                                        path: `enable-registrations`,
                                        element: <EnableRegistrations />
                                    },
                                    {
                                        path: `useraccess`,
                                        element: <UserAccess />
                                    }
                                ]
                            },
                            {
                                path: `admin/management`,
                                element: <ProtectRoute redirectTo="/dashboard">
                                        <AdminTab />
                                    </ProtectRoute>
                            },
                            {
                                index: true,
                                element: <Navigate to="metadata/manager/resolvers" replace />
                            }
                        ],
                    },
                    {
                        path: `metadata/:type/:id/`,
                        element: <Metadata />,
                        children: [
                            {
                                path: `configuration/options`,
                                element: <MetadataDetail>
                                            <MetadataOptions></MetadataOptions>
                                        </MetadataDetail>,
                            },
                            {
                                path: `configuration/xml`,
                                element: <MetadataDetail>
                                            <MetadataXml></MetadataXml>
                                        </MetadataDetail>,
                            },
                            {
                                path: `configuration/history`,
                                element: <MetadataDetail>
                                            <MetadataHistory></MetadataHistory>
                                        </MetadataDetail>,
                            },
                            {
                                path: `configuration/compare`,
                                element: <MetadataDetail>
                                            <MetadataComparison></MetadataComparison>
                                        </MetadataDetail>,
                            },
                            {
                                path: `configuration/version/:versionId/options`,
                                element: <MetadataDetail>
                                            <MetadataVersion></MetadataVersion>
                                        </MetadataDetail>,
                            },
                            {
                                path: `edit/:section`,
                                element: <MetadataEdit />,
                            },
                            {
                                path: `restore/:versionId/:section`,
                                element: <MetadataConfirmRestore />,
                            },
                            {
                                path: `restore/:versionId/:section/edit`,
                                element: <MetadataRestore />,
                            },
                            {
                                index: true,
                                element: <Navigate to={`configuration/options`} />,
                            },
                        ]
                    },
                    {
                        path: 'metadata/source/new',
                        element: <NewSource />,
                        children: [
                            {
                                path: `blank`,
                                element: <MetadataSourceProtocolSelector>
                                        {(data, onRestart) =>
                                        <MetadataSchema type={data.protocol} wizard={true}>
                                            <MetadataWizard type="source"
                                                onCallback={onRestart}
                                                data={{
                                                    protocol: data.protocol,
                                                    serviceProviderName: data.serviceProviderName,
                                                    entityId: data.entityId
                                                }} />
                                        </MetadataSchema>
                                        }
                                    </MetadataSourceProtocolSelector>,
                            },
                            {
                                path: `upload`,
                                element: <MetadataUpload />,
                            },
                            {
                                path: `copy`,
                                element: <MetadataSchema type={'SAML'} wizard={true}>
                                        <MetadataCopy />
                                    </MetadataSchema>,
                            },
                            {
                                index: true,
                                element: <Navigate to={`blank`} />,
                            },
                        ]
                    },
                    {
                        path: `metadata/provider/new`,
                        element: <ProtectRoute redirectTo="/dashboard">
                            <NewProvider />
                        </ProtectRoute>
                    },
                    {
                        path: `metadata/provider/:id/filter`,
                        element: <Filter />,
                        children: [
                            {
                                path: `list`,
                                element: <MetadataSelector type="provider">
                                    {(entity) =>
                                        <MetadataSchema type={entity['@type']}>
                                            <MetadataFilterList />
                                        </MetadataSchema>
                                    }
                                </MetadataSelector>,
                            },
                            {
                                path: `new/:section`,
                                element: <NewFilter />
                            },
                            {
                                path: `:filterId/edit/:section`,
                                element: <MetadataFilterSelector>
                                <EditFilter />
                            </MetadataFilterSelector>
                            },
                            {
                                path: `new`,
                                element: <Navigate to={`common`} />
                            }
                        ]
                    },
                    {
                        path: `groups`,
                        element: <Groups />,
                        children: [
                            {
                                path: `list`,
                                element: <GroupsProvider>
                                {(groups, onDelete) =>
                                    <GroupsList groups={groups} onDelete={onDelete} />
                                }
                            </GroupsProvider>,
                            },
                            {
                                path: `new`,
                                element: <GroupsProvider>
                                {(groups, onDelete, loading) =>
                                    <Fragment>{ loading ? <div className="d-flex justify-content-center text-primary"><Spinner size="4x" /></div> : <NewGroup groups={groups} /> }</Fragment>
                                }
                            </GroupsProvider>,
                            },
                            {
                                path: `:id/edit`,
                                element: <GroupsProvider>
                                {(groups, onDelete, loading) =>
                                    <Fragment>{ loading ? <div className="d-flex justify-content-center text-primary"><Spinner size="4x" /></div> : <EditGroup groups={groups} /> }</Fragment>
                                }
                            </GroupsProvider>,
                            },
                            {
                                index: true,
                                element: <Navigate to={`list`} />,
                            }
                        ]
                    },
                    {
                        path: `configurations`,
                        element: <Groups />,
                        children: [
                            {
                                path: `list`,
                                element: <ConfigurationsProvider>
                                {(configurations, onDelete) =>
                                    <ConfigurationList configurations={configurations} onDelete={onDelete} />
                                }
                            </ConfigurationsProvider>,
                            },
                            {
                                path: `new`,
                                element:<ConfigurationsProvider>
                                {(configurations) =>
                                    <NewConfiguration configurations={configurations} />
                                }
                            </ConfigurationsProvider>,
                            },
                            {
                                path: `:id/edit`,
                                element: <ConfigurationsProvider>
                                {(configurations) =>
                                    <EditConfiguration configurations={configurations} />
                                }
                            </ConfigurationsProvider>,
                            },
                            {
                                index: true,
                                element: <Navigate to={`list`} />,
                            }
                        ]
                    },
                    {
                        path: `roles`,
                        element: <Roles />,
                        children: [
                            {
                                path: `list`,
                                element: <RolesProvider>
                                {(roles, onDelete) =>
                                    <RoleList roles={roles} onDelete={onDelete} />
                                }
                            </RolesProvider>,
                            },
                            {
                                path: `new`,
                                element:<NewRole />,
                            },
                            {
                                path: `:id/edit`,
                                element: <EditRole />,
                            },
                            {
                                index: true,
                                element: <Navigate to={`list`} />,
                            }
                        ]
                    },
                    {
                        path: `dynamic-registration`,
                        element: <DynamicRegistration />,
                        children: [
                            {
                                path: `new`,
                                element: <DynamicRegistrationCreate />,
                            },
                            {
                                path: `:id`,
                                element: <DynamicRegistrationDetail />,
                            },
                            {
                                path: `:id/edit`,
                                element: <DynamicRegistrationEdit />,
                            }
                        ]
                    },
                    {
                        path: `metadata/attributes`,
                        element: <ProtectRoute redirectTo="/dashboard">
                            <Attribute />
                        </ProtectRoute>,
                        children: [
                            {
                                path: `list`,
                                element: <MetadataAttributes>
                                    {(entities, onDelete) =>
                                        <MetadataAttributeList entities={entities} onDelete={onDelete} />
                                    }
                                </MetadataAttributes>,
                            },
                            {
                                path: `new`,
                                element:<NewAttribute/>,
                            },
                            {
                                path: `:id/edit`,
                                element: <MetadataAttributeEdit />,
                            },
                            {
                                path: `bundles`,
                                element: <MetadataAttributeBundles />
                            },
                            {
                                path: `bundles/new`,
                                element: <NewBundle />
                            },
                            {
                                path: `bundles/:id/edit`,
                                element: <MetadataAttributeBundleEdit />
                            },
                            {
                                index: true,
                                element: <Navigate to={`list`} />,
                            }
                        ]
                    }
                ]
            },
            
        ]
    }
], {
    basename: BASE_PATH
});
