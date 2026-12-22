-- Dados de desenvolvimento. Revise os vínculos antes de publicar.
insert into public.poi (id, vector_id, name, category, aliases, published) values
('00000000-0000-4000-8000-000000000008', 'p0-008', 'Restaurante Universitário', 'RESTAURANTE_UNIVERSITARIO', array['RU'], true),
('00000000-0000-4000-8000-000000000012', 'p0-012', 'Estacionamento de motos', 'ESTACIONAMENTO_MOTOS', '{}', true),
('00000000-0000-4000-8000-000000000013', 'p0-013', 'Bicicletário', 'BICICLETARIO', '{}', true),
('00000000-0000-4000-8000-000000000014', 'p0-014', 'Estacionamento de carros 1', 'ESTACIONAMENTO_CARROS', '{}', true),
('00000000-0000-4000-8000-000000000015', 'p0-015', 'Estacionamento de carros 2', 'ESTACIONAMENTO_CARROS', '{}', true),
('00000000-0000-4000-8000-000000000016', 'p0-016', 'Estacionamento de carros 3', 'ESTACIONAMENTO_CARROS', '{}', true)
on conflict (vector_id) do nothing;
