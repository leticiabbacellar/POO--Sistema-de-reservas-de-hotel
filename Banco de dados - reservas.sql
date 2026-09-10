create database hotel_reservas

use hotel_reservas 


create table tipo_quarto(
	id_tipo_q int auto_increment primary key,
	nome_tq varchar(50) not null,
	descricao text,
	capacidade int not null, 
	preco_diaria decimal (10,2) not null,
	constraint chk_preco check (preco_diaria>0),
	constraint chk_capacidade check (preco_diaria>0)
);


create table quarto (
	id_quarto int auto_increment primary key,
	numero int not null unique,
	andar int not null,
	id_tipo_q int not null,
	status enum ('disponivel', 'ocupado', 'manutencao') not null default 'disponivel',
	foreign key (id_tipo_q) references tipo_quarto(id_tipo_q)
);

describe quarto;

create table hospede(
	id_hospede int auto_increment primary key,
	nome_hospede varchar (100) not null,
	cpf varchar(11) not null unique,
	email_hospede varchar(100) unique ,
	telefone varchar(20),
	endereco varchar(255),
	data_nascimento date
);

create table funcionario (
	id_funcionario int auto_increment primary key,
	nome varchar(100) not null,
	cargo varchar (50) not null,
	email varchar(100) unique
);
ALTER TABLE funcionario ADD COLUMN senha VARCHAR(100) NOT NULL DEFAULT 'mudar123';

create table reserva (
	id_reserva int auto_increment primary key,
	id_hospede int not null,
	id_quarto int not null,
	id_funcionario int, 
	data_checkin date not null,
	data_checkout date not null,
	valor_total decimal (10,2),
	status enum ('pendente', 'confirmada', 'cancelada', 'concluida') not null,
	data_criada timestamp default current_timestamp,
	foreign key (id_hospede) references hospede(id_hospede),
	foreign key (id_quarto) references quarto(id_quarto),
	foreign key (id_funcionario) references funcionario(id_funcionario),
	constraint chk_data check (data_checkout>data_checkin)
);

DESCRIBE hospede;
DESCRIBE funcionario;
DESCRIBE reserva;

INSERT INTO tipo_quarto (nome, descricao, capacidade, preco_diaria)
VALUES ('Standard', 'Quarto padrão com cama de casal', 2, 150.00);

INSERT INTO quarto (numero, andar, id_tipo_q, status)
VALUES (101, 1, 1, 'disponivel');
INSERT INTO quarto (numero, andar, id_tipo_q, status)
VALUES (102, 1, 1, 'disponivel');


insert into funcionario (nome, cargo, email)
values ('luisa', 'recepcionista', 'luisa@hotel.com');

select * from funcionario;