import React from 'react';
import {
  Form,
  FormGroup,
  TextInput,
  TextArea,
} from '@carbon/react';

export interface MetadataValues {
  name: string;
  key: string;
  description: string;
  category: string;
}

interface Props {
  values: MetadataValues;
  onChange: (values: MetadataValues) => void;
  isNewPrompt: boolean;
}

const MetadataPanel: React.FC<Props> = ({ values, onChange, isNewPrompt }) => {
  const set = (field: keyof MetadataValues) =>
    (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
      onChange({ ...values, [field]: e.target.value });

  return (
    <Form>
      <FormGroup legendText="Prompt Details">
        <TextInput
          id="meta-name"
          labelText="Name"
          value={values.name}
          onChange={set('name')}
          placeholder="My Prompt"
        />
        <TextInput
          id="meta-key"
          labelText="Key (slug)"
          value={values.key}
          onChange={set('key')}
          placeholder="my-prompt"
          disabled={!isNewPrompt}
          helperText={!isNewPrompt ? 'Key cannot be changed after creation' : undefined}
        />
        <TextInput
          id="meta-category"
          labelText="Category"
          value={values.category}
          onChange={set('category')}
          placeholder="e.g. summarization"
        />
        <TextArea
          id="meta-description"
          labelText="Description"
          value={values.description}
          onChange={set('description') as any}
          placeholder="Describe what this prompt does…"
          rows={3}
        />
      </FormGroup>
    </Form>
  );
};

export default MetadataPanel;
