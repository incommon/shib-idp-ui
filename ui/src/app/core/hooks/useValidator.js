import React from 'react';

export function useValidator (data, validations) {

    const errors = React.useMemo(() => {
        const errors = {};
        for (const key in validations) {
            const value = data[key];
            const validation = validations[key];
            if (validation?.required?.value && !value) {
                errors[key] = validation?.required?.message;
            }

            const pattern = validation?.pattern;
            if (pattern?.value && !RegExp(pattern.value).test(value)) {
                errors[key] = pattern.message;
            }

            const custom = validation?.custom;
            if (custom?.isValid && !custom.isValid(value)) {
                errors[key] = custom.message;
            }
        }

        return errors;
    }, [data, validations]);

    return {
        data,
        errors,
    };
};