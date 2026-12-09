insert into neighbourhoods (id, name) values
    (1, 'Qendra'),
    (2, 'Dardania'),
    (3, 'Ulpiana');

insert into departments (id, name) values
    (1, 'Sektori i rrugëve'),
    (2, 'Sektori i ndriçimit publik'),
    (3, 'Sektori i mbeturinave');

insert into users (id, full_name, email, role, neighbourhood_id, department_id) values
    (1, 'Arta Krasniqi', 'arta.krasniqi@ekolagja.test', 'RESIDENT', 1, null),
    (2, 'Driton Berisha', 'driton.berisha@ekolagja.test', 'RESIDENT', 2, null),
    (3, 'Vjosa Gashi', 'vjosa.gashi@ekolagja.test', 'RESIDENT', 3, null),
    (4, 'Blerim Hoxha', 'blerim.hoxha@ekolagja.test', 'RESIDENT', 1, null),
    (5, 'Teuta Morina', 'teuta.morina@ekolagja.test', 'RESIDENT', 2, null),
    (11, 'Besnik Shala', 'besnik.shala@ekolagja.test', 'OFFICIAL', null, 1),
    (12, 'Lirie Bytyqi', 'lirie.bytyqi@ekolagja.test', 'OFFICIAL', null, 1),
    (13, 'Gëzim Rexhepi', 'gezim.rexhepi@ekolagja.test', 'OFFICIAL', null, 1),
    (21, 'Mimoza Kelmendi', 'mimoza.kelmendi@ekolagja.test', 'OFFICIAL', null, 2),
    (22, 'Fatos Hasani', 'fatos.hasani@ekolagja.test', 'OFFICIAL', null, 2),
    (23, 'Shpresa Ahmeti', 'shpresa.ahmeti@ekolagja.test', 'OFFICIAL', null, 2),
    (31, 'Agron Dervishi', 'agron.dervishi@ekolagja.test', 'OFFICIAL', null, 3),
    (32, 'Valbona Mustafa', 'valbona.mustafa@ekolagja.test', 'OFFICIAL', null, 3),
    (33, 'Ilir Sopi', 'ilir.sopi@ekolagja.test', 'OFFICIAL', null, 3),
    (90, 'Administratori', 'admin@ekolagja.test', 'ADMINISTRATOR', null, null);

insert into official_neighbourhoods (official_id, neighbourhood_id) values
    (12, 1), (13, 2), (13, 3),
    (22, 1), (23, 2), (23, 3),
    (32, 1), (33, 2), (33, 3);

alter table neighbourhoods alter column id restart with 100;
alter table departments alter column id restart with 100;
alter table users alter column id restart with 1000;
