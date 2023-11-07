import { configureStore } from '@reduxjs/toolkit';
import { setupListeners } from '@reduxjs/toolkit/query';
import { UserAdminApi } from './user/UserApi';
import { DynamicRegistrationApi } from './dynamic-registration/DynamicRegistrationApi';
import { MetadataSourceApi } from './metadata/SourceApi';
import { NotificationSlice } from './notifications/NotificationSlice';
import { ConfigurationApi } from './configurations/ConfigurationApi';
import { PropertyApi } from './configurations/PropertyApi';
import { rtkQueryErrorLogger } from './errorHandler';
import { ConfigurationSlice } from './configurations/ConfigurationSlice';

export const store = configureStore({
  reducer: {
    [UserAdminApi.reducerPath]: UserAdminApi.reducer,
    [DynamicRegistrationApi.reducerPath]: DynamicRegistrationApi.reducer,
    [MetadataSourceApi.reducerPath]: MetadataSourceApi.reducer,
    [PropertyApi.reducerPath]: PropertyApi.reducer,
    [ConfigurationApi.reducerPath]: ConfigurationApi.reducer,
    notification: NotificationSlice.reducer,
    configuration: ConfigurationSlice.reducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware().concat(
      rtkQueryErrorLogger,
      UserAdminApi.middleware,
      DynamicRegistrationApi.middleware,
      MetadataSourceApi.middleware,
      PropertyApi.middleware,
      ConfigurationApi.middleware,
    )
});

setupListeners(store.dispatch);