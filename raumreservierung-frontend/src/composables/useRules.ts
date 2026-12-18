type RuleValue = string | number | null | undefined | unknown[];
type ListRuleValue = unknown[];
type FileRuleValue = File | File[] | null;

export const useRules = () => ({
  required: (msg: string) => (value: RuleValue) => {
    if (Array.isArray(value)) {
      return value.length > 0 || msg;
    }
    return !!value || msg;
  },

  minLength: (min: number, msg: string) => (value: RuleValue) =>
    !value || String(value).length >= min || msg,

  maxLength: (max: number, msg: string) => (value: RuleValue) =>
    !value || String(value).length <= max || msg,

  maxFileSize: (maxBytes: number, msg: string) => (value: FileRuleValue) => {
    const file = Array.isArray(value) ? value[0] : value;
    return !file || file.size <= maxBytes || msg;
  },

  minListLength: (min: number, msg: string) => (value: ListRuleValue) =>
    !value || value.length >= min || msg,
});
