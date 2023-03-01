import { isRejectedWithValue } from '@reduxjs/toolkit';
import { createNotificationAction, NotificationTypes } from './notifications/NotificationSlice';


export const rtkQueryErrorLogger = (api) => (next) => (action) => {

    const { dispatch } = api;
    
    if (isRejectedWithValue(action)) {
        const { payload } = action;
        const { data } = payload;
        const { errorCode, errorMessage } = data;
        dispatch(createNotificationAction(`${errorCode} - ${errorMessage}`, NotificationTypes.ERROR));
    }

    return next(action);
}