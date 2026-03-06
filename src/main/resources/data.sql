-- Données insérées automatiquement au démarrage de l'application

INSERT INTO client (code_client, nom, adresse, ville, code_postal)
VALUES ('CU2203-0005', 'Mon client SAS', '45, rue du test', 'Paris', '75016')
ON CONFLICT (code_client) DO NOTHING;

INSERT INTO tva (taux, date_debut)
VALUES (20.00, '2014-01-01'),
       (7.00,  '2014-01-01'),
       (5.50,  '2014-01-01')
ON CONFLICT DO NOTHING;

INSERT INTO produit (nom_produit, description)
VALUES ('Mon produit A', 'Prestation de service A'),
       ('Mon produit B', 'Prestation de service B'),
       ('Mon produit C', 'Prestation de service C'),
       ('Mon produit D', 'Prestation de service D')
ON CONFLICT DO NOTHING;
