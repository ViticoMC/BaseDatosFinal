--
-- PostgreSQL database dump
--

-- Dumped from database version 17.4
-- Dumped by pg_dump version 17.4

-- Started on 2026-06-24 13:34:01

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 218 (class 1259 OID 192690)
-- Name: categoria; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.categoria (
    id_categoria integer NOT NULL,
    nombre character varying(100) NOT NULL,
    descripcion text
);


ALTER TABLE public.categoria OWNER TO postgres;

--
-- TOC entry 217 (class 1259 OID 192689)
-- Name: categoria_id_categoria_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.categoria_id_categoria_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.categoria_id_categoria_seq OWNER TO postgres;

--
-- TOC entry 5028 (class 0 OID 0)
-- Dependencies: 217
-- Name: categoria_id_categoria_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.categoria_id_categoria_seq OWNED BY public.categoria.id_categoria;


--
-- TOC entry 224 (class 1259 OID 192721)
-- Name: cliente; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cliente (
    id_cliente integer NOT NULL,
    nombre character varying(150) NOT NULL,
    telefono character varying(20)
);


ALTER TABLE public.cliente OWNER TO postgres;

--
-- TOC entry 223 (class 1259 OID 192720)
-- Name: cliente_id_cliente_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.cliente_id_cliente_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cliente_id_cliente_seq OWNER TO postgres;

--
-- TOC entry 5029 (class 0 OID 0)
-- Dependencies: 223
-- Name: cliente_id_cliente_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.cliente_id_cliente_seq OWNED BY public.cliente.id_cliente;


--
-- TOC entry 228 (class 1259 OID 192735)
-- Name: entrada; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.entrada (
    id_entrada integer NOT NULL,
    fecha_recepcion date NOT NULL,
    cantidad_recibida numeric(10,2) NOT NULL,
    costo_unitario numeric(10,2) NOT NULL,
    fecha_caducidad date,
    id_factura_compra integer NOT NULL,
    id_proveedor integer,
    id_material integer NOT NULL,
    id_cliente_propietario integer,
    CONSTRAINT entrada_cantidad_recibida_check CHECK ((cantidad_recibida > (0)::numeric)),
    CONSTRAINT entrada_costo_unitario_check CHECK ((costo_unitario >= (0)::numeric))
);


ALTER TABLE public.entrada OWNER TO postgres;

--
-- TOC entry 227 (class 1259 OID 192734)
-- Name: entrada_id_entrada_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.entrada_id_entrada_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.entrada_id_entrada_seq OWNER TO postgres;

--
-- TOC entry 5030 (class 0 OID 0)
-- Dependencies: 227
-- Name: entrada_id_entrada_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.entrada_id_entrada_seq OWNED BY public.entrada.id_entrada;


--
-- TOC entry 226 (class 1259 OID 192728)
-- Name: factura_compra; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.factura_compra (
    id_factura_compra integer NOT NULL,
    numero character varying(50) NOT NULL,
    fecha_emision date NOT NULL,
    monto_total numeric(10,2) NOT NULL
);


ALTER TABLE public.factura_compra OWNER TO postgres;

--
-- TOC entry 225 (class 1259 OID 192727)
-- Name: factura_compra_id_factura_compra_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.factura_compra_id_factura_compra_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.factura_compra_id_factura_compra_seq OWNER TO postgres;

--
-- TOC entry 5031 (class 0 OID 0)
-- Dependencies: 225
-- Name: factura_compra_id_factura_compra_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.factura_compra_id_factura_compra_seq OWNED BY public.factura_compra.id_factura_compra;


--
-- TOC entry 238 (class 1259 OID 192820)
-- Name: factura_venta; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.factura_venta (
    id_factura_venta integer NOT NULL,
    numero character varying(50) NOT NULL,
    fecha date NOT NULL,
    monto_total numeric(10,2) NOT NULL,
    id_cliente integer NOT NULL,
    id_lote_salida integer NOT NULL,
    CONSTRAINT factura_venta_monto_total_check CHECK ((monto_total >= (0)::numeric))
);


ALTER TABLE public.factura_venta OWNER TO postgres;

--
-- TOC entry 237 (class 1259 OID 192819)
-- Name: factura_venta_id_factura_venta_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.factura_venta_id_factura_venta_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.factura_venta_id_factura_venta_seq OWNER TO postgres;

--
-- TOC entry 5032 (class 0 OID 0)
-- Dependencies: 237
-- Name: factura_venta_id_factura_venta_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.factura_venta_id_factura_venta_seq OWNED BY public.factura_venta.id_factura_venta;


--
-- TOC entry 234 (class 1259 OID 192794)
-- Name: lote_salida; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.lote_salida (
    id_lote_salida integer NOT NULL,
    fecha_envio date NOT NULL,
    destino character varying(255) NOT NULL
);


ALTER TABLE public.lote_salida OWNER TO postgres;

--
-- TOC entry 233 (class 1259 OID 192793)
-- Name: lote_salida_id_lote_salida_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.lote_salida_id_lote_salida_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.lote_salida_id_lote_salida_seq OWNER TO postgres;

--
-- TOC entry 5033 (class 0 OID 0)
-- Dependencies: 233
-- Name: lote_salida_id_lote_salida_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.lote_salida_id_lote_salida_seq OWNED BY public.lote_salida.id_lote_salida;


--
-- TOC entry 220 (class 1259 OID 192699)
-- Name: material; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.material (
    id_material integer NOT NULL,
    nombre character varying(100) NOT NULL,
    descripcion text,
    unidad_medida character varying(50) NOT NULL,
    stock_minimo integer DEFAULT 0 NOT NULL,
    id_categoria integer NOT NULL
);


ALTER TABLE public.material OWNER TO postgres;

--
-- TOC entry 219 (class 1259 OID 192698)
-- Name: material_id_material_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.material_id_material_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.material_id_material_seq OWNER TO postgres;

--
-- TOC entry 5034 (class 0 OID 0)
-- Dependencies: 219
-- Name: material_id_material_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.material_id_material_seq OWNED BY public.material.id_material;


--
-- TOC entry 236 (class 1259 OID 192801)
-- Name: producto; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.producto (
    id_producto integer NOT NULL,
    nombre character varying(150) NOT NULL,
    cantidad_producida integer NOT NULL,
    fecha_produccion date NOT NULL,
    precio_venta_unitario numeric(10,2) NOT NULL,
    id_proyecto integer NOT NULL,
    id_lote_salida integer,
    CONSTRAINT producto_cantidad_producida_check CHECK ((cantidad_producida > 0)),
    CONSTRAINT producto_precio_venta_unitario_check CHECK ((precio_venta_unitario >= (0)::numeric))
);


ALTER TABLE public.producto OWNER TO postgres;

--
-- TOC entry 235 (class 1259 OID 192800)
-- Name: producto_id_producto_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.producto_id_producto_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.producto_id_producto_seq OWNER TO postgres;

--
-- TOC entry 5035 (class 0 OID 0)
-- Dependencies: 235
-- Name: producto_id_producto_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.producto_id_producto_seq OWNED BY public.producto.id_producto;


--
-- TOC entry 222 (class 1259 OID 192714)
-- Name: proveedor; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.proveedor (
    id_proveedor integer NOT NULL,
    nombre character varying(150) NOT NULL,
    telefono character varying(20),
    correo character varying(100)
);


ALTER TABLE public.proveedor OWNER TO postgres;

--
-- TOC entry 221 (class 1259 OID 192713)
-- Name: proveedor_id_proveedor_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.proveedor_id_proveedor_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.proveedor_id_proveedor_seq OWNER TO postgres;

--
-- TOC entry 5036 (class 0 OID 0)
-- Dependencies: 221
-- Name: proveedor_id_proveedor_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.proveedor_id_proveedor_seq OWNED BY public.proveedor.id_proveedor;


--
-- TOC entry 230 (class 1259 OID 192764)
-- Name: proyecto; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.proyecto (
    id_proyecto integer NOT NULL,
    codigo_nombre character varying(150) NOT NULL,
    fecha_inicio date NOT NULL,
    fecha_fin_prevista date,
    id_cliente integer NOT NULL
);


ALTER TABLE public.proyecto OWNER TO postgres;

--
-- TOC entry 229 (class 1259 OID 192763)
-- Name: proyecto_id_proyecto_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.proyecto_id_proyecto_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.proyecto_id_proyecto_seq OWNER TO postgres;

--
-- TOC entry 5037 (class 0 OID 0)
-- Dependencies: 229
-- Name: proyecto_id_proyecto_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.proyecto_id_proyecto_seq OWNED BY public.proyecto.id_proyecto;


--
-- TOC entry 232 (class 1259 OID 192776)
-- Name: salida; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.salida (
    id_salida integer NOT NULL,
    fecha date NOT NULL,
    cantidad numeric(10,2) NOT NULL,
    id_entrada integer NOT NULL,
    id_proyecto integer NOT NULL,
    CONSTRAINT salida_cantidad_check CHECK ((cantidad > (0)::numeric))
);


ALTER TABLE public.salida OWNER TO postgres;

--
-- TOC entry 231 (class 1259 OID 192775)
-- Name: salida_id_salida_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.salida_id_salida_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.salida_id_salida_seq OWNER TO postgres;

--
-- TOC entry 5038 (class 0 OID 0)
-- Dependencies: 231
-- Name: salida_id_salida_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.salida_id_salida_seq OWNED BY public.salida.id_salida;


--
-- TOC entry 239 (class 1259 OID 192839)
-- Name: suministra; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.suministra (
    id_proveedor integer NOT NULL,
    id_material integer NOT NULL,
    precio_suministro numeric(10,2) NOT NULL,
    CONSTRAINT suministra_precio_suministro_check CHECK ((precio_suministro >= (0)::numeric))
);


ALTER TABLE public.suministra OWNER TO postgres;

--
-- TOC entry 4796 (class 2604 OID 192693)
-- Name: categoria id_categoria; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.categoria ALTER COLUMN id_categoria SET DEFAULT nextval('public.categoria_id_categoria_seq'::regclass);


--
-- TOC entry 4800 (class 2604 OID 192724)
-- Name: cliente id_cliente; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cliente ALTER COLUMN id_cliente SET DEFAULT nextval('public.cliente_id_cliente_seq'::regclass);


--
-- TOC entry 4802 (class 2604 OID 192738)
-- Name: entrada id_entrada; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.entrada ALTER COLUMN id_entrada SET DEFAULT nextval('public.entrada_id_entrada_seq'::regclass);


--
-- TOC entry 4801 (class 2604 OID 192731)
-- Name: factura_compra id_factura_compra; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.factura_compra ALTER COLUMN id_factura_compra SET DEFAULT nextval('public.factura_compra_id_factura_compra_seq'::regclass);


--
-- TOC entry 4807 (class 2604 OID 192823)
-- Name: factura_venta id_factura_venta; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.factura_venta ALTER COLUMN id_factura_venta SET DEFAULT nextval('public.factura_venta_id_factura_venta_seq'::regclass);


--
-- TOC entry 4805 (class 2604 OID 192797)
-- Name: lote_salida id_lote_salida; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lote_salida ALTER COLUMN id_lote_salida SET DEFAULT nextval('public.lote_salida_id_lote_salida_seq'::regclass);


--
-- TOC entry 4797 (class 2604 OID 192702)
-- Name: material id_material; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.material ALTER COLUMN id_material SET DEFAULT nextval('public.material_id_material_seq'::regclass);


--
-- TOC entry 4806 (class 2604 OID 192804)
-- Name: producto id_producto; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.producto ALTER COLUMN id_producto SET DEFAULT nextval('public.producto_id_producto_seq'::regclass);


--
-- TOC entry 4799 (class 2604 OID 192717)
-- Name: proveedor id_proveedor; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proveedor ALTER COLUMN id_proveedor SET DEFAULT nextval('public.proveedor_id_proveedor_seq'::regclass);


--
-- TOC entry 4803 (class 2604 OID 192767)
-- Name: proyecto id_proyecto; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto ALTER COLUMN id_proyecto SET DEFAULT nextval('public.proyecto_id_proyecto_seq'::regclass);


--
-- TOC entry 4804 (class 2604 OID 192779)
-- Name: salida id_salida; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.salida ALTER COLUMN id_salida SET DEFAULT nextval('public.salida_id_salida_seq'::regclass);


--
-- TOC entry 5001 (class 0 OID 192690)
-- Dependencies: 218
-- Data for Name: categoria; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.categoria (id_categoria, nombre, descripcion) FROM stdin;
\.


--
-- TOC entry 5007 (class 0 OID 192721)
-- Dependencies: 224
-- Data for Name: cliente; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.cliente (id_cliente, nombre, telefono) FROM stdin;
\.


--
-- TOC entry 5011 (class 0 OID 192735)
-- Dependencies: 228
-- Data for Name: entrada; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.entrada (id_entrada, fecha_recepcion, cantidad_recibida, costo_unitario, fecha_caducidad, id_factura_compra, id_proveedor, id_material, id_cliente_propietario) FROM stdin;
\.


--
-- TOC entry 5009 (class 0 OID 192728)
-- Dependencies: 226
-- Data for Name: factura_compra; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.factura_compra (id_factura_compra, numero, fecha_emision, monto_total) FROM stdin;
\.


--
-- TOC entry 5021 (class 0 OID 192820)
-- Dependencies: 238
-- Data for Name: factura_venta; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.factura_venta (id_factura_venta, numero, fecha, monto_total, id_cliente, id_lote_salida) FROM stdin;
\.


--
-- TOC entry 5017 (class 0 OID 192794)
-- Dependencies: 234
-- Data for Name: lote_salida; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.lote_salida (id_lote_salida, fecha_envio, destino) FROM stdin;
\.


--
-- TOC entry 5003 (class 0 OID 192699)
-- Dependencies: 220
-- Data for Name: material; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.material (id_material, nombre, descripcion, unidad_medida, stock_minimo, id_categoria) FROM stdin;
\.


--
-- TOC entry 5019 (class 0 OID 192801)
-- Dependencies: 236
-- Data for Name: producto; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.producto (id_producto, nombre, cantidad_producida, fecha_produccion, precio_venta_unitario, id_proyecto, id_lote_salida) FROM stdin;
\.


--
-- TOC entry 5005 (class 0 OID 192714)
-- Dependencies: 222
-- Data for Name: proveedor; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.proveedor (id_proveedor, nombre, telefono, correo) FROM stdin;
\.


--
-- TOC entry 5013 (class 0 OID 192764)
-- Dependencies: 230
-- Data for Name: proyecto; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.proyecto (id_proyecto, codigo_nombre, fecha_inicio, fecha_fin_prevista, id_cliente) FROM stdin;
\.


--
-- TOC entry 5015 (class 0 OID 192776)
-- Dependencies: 232
-- Data for Name: salida; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.salida (id_salida, fecha, cantidad, id_entrada, id_proyecto) FROM stdin;
\.


--
-- TOC entry 5022 (class 0 OID 192839)
-- Dependencies: 239
-- Data for Name: suministra; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.suministra (id_proveedor, id_material, precio_suministro) FROM stdin;
\.


--
-- TOC entry 5039 (class 0 OID 0)
-- Dependencies: 217
-- Name: categoria_id_categoria_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.categoria_id_categoria_seq', 1, false);


--
-- TOC entry 5040 (class 0 OID 0)
-- Dependencies: 223
-- Name: cliente_id_cliente_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.cliente_id_cliente_seq', 1, false);


--
-- TOC entry 5041 (class 0 OID 0)
-- Dependencies: 227
-- Name: entrada_id_entrada_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.entrada_id_entrada_seq', 1, false);


--
-- TOC entry 5042 (class 0 OID 0)
-- Dependencies: 225
-- Name: factura_compra_id_factura_compra_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.factura_compra_id_factura_compra_seq', 1, false);


--
-- TOC entry 5043 (class 0 OID 0)
-- Dependencies: 237
-- Name: factura_venta_id_factura_venta_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.factura_venta_id_factura_venta_seq', 1, false);


--
-- TOC entry 5044 (class 0 OID 0)
-- Dependencies: 233
-- Name: lote_salida_id_lote_salida_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.lote_salida_id_lote_salida_seq', 1, false);


--
-- TOC entry 5045 (class 0 OID 0)
-- Dependencies: 219
-- Name: material_id_material_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.material_id_material_seq', 1, false);


--
-- TOC entry 5046 (class 0 OID 0)
-- Dependencies: 235
-- Name: producto_id_producto_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.producto_id_producto_seq', 1, false);


--
-- TOC entry 5047 (class 0 OID 0)
-- Dependencies: 221
-- Name: proveedor_id_proveedor_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.proveedor_id_proveedor_seq', 1, false);


--
-- TOC entry 5048 (class 0 OID 0)
-- Dependencies: 229
-- Name: proyecto_id_proyecto_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.proyecto_id_proyecto_seq', 1, false);


--
-- TOC entry 5049 (class 0 OID 0)
-- Dependencies: 231
-- Name: salida_id_salida_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.salida_id_salida_seq', 1, false);


--
-- TOC entry 4816 (class 2606 OID 192697)
-- Name: categoria categoria_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.categoria
    ADD CONSTRAINT categoria_pkey PRIMARY KEY (id_categoria);


--
-- TOC entry 4822 (class 2606 OID 192726)
-- Name: cliente cliente_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cliente
    ADD CONSTRAINT cliente_pkey PRIMARY KEY (id_cliente);


--
-- TOC entry 4826 (class 2606 OID 192742)
-- Name: entrada entrada_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.entrada
    ADD CONSTRAINT entrada_pkey PRIMARY KEY (id_entrada);


--
-- TOC entry 4824 (class 2606 OID 192733)
-- Name: factura_compra factura_compra_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.factura_compra
    ADD CONSTRAINT factura_compra_pkey PRIMARY KEY (id_factura_compra);


--
-- TOC entry 4836 (class 2606 OID 192828)
-- Name: factura_venta factura_venta_id_lote_salida_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.factura_venta
    ADD CONSTRAINT factura_venta_id_lote_salida_key UNIQUE (id_lote_salida);


--
-- TOC entry 4838 (class 2606 OID 192826)
-- Name: factura_venta factura_venta_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.factura_venta
    ADD CONSTRAINT factura_venta_pkey PRIMARY KEY (id_factura_venta);


--
-- TOC entry 4832 (class 2606 OID 192799)
-- Name: lote_salida lote_salida_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.lote_salida
    ADD CONSTRAINT lote_salida_pkey PRIMARY KEY (id_lote_salida);


--
-- TOC entry 4818 (class 2606 OID 192707)
-- Name: material material_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.material
    ADD CONSTRAINT material_pkey PRIMARY KEY (id_material);


--
-- TOC entry 4834 (class 2606 OID 192808)
-- Name: producto producto_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.producto
    ADD CONSTRAINT producto_pkey PRIMARY KEY (id_producto);


--
-- TOC entry 4820 (class 2606 OID 192719)
-- Name: proveedor proveedor_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proveedor
    ADD CONSTRAINT proveedor_pkey PRIMARY KEY (id_proveedor);


--
-- TOC entry 4828 (class 2606 OID 192769)
-- Name: proyecto proyecto_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto
    ADD CONSTRAINT proyecto_pkey PRIMARY KEY (id_proyecto);


--
-- TOC entry 4830 (class 2606 OID 192782)
-- Name: salida salida_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.salida
    ADD CONSTRAINT salida_pkey PRIMARY KEY (id_salida);


--
-- TOC entry 4840 (class 2606 OID 192844)
-- Name: suministra suministra_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.suministra
    ADD CONSTRAINT suministra_pkey PRIMARY KEY (id_proveedor, id_material);


--
-- TOC entry 4842 (class 2606 OID 192758)
-- Name: entrada entrada_id_cliente_propietario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.entrada
    ADD CONSTRAINT entrada_id_cliente_propietario_fkey FOREIGN KEY (id_cliente_propietario) REFERENCES public.cliente(id_cliente);


--
-- TOC entry 4843 (class 2606 OID 192743)
-- Name: entrada entrada_id_factura_compra_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.entrada
    ADD CONSTRAINT entrada_id_factura_compra_fkey FOREIGN KEY (id_factura_compra) REFERENCES public.factura_compra(id_factura_compra);


--
-- TOC entry 4844 (class 2606 OID 192753)
-- Name: entrada entrada_id_material_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.entrada
    ADD CONSTRAINT entrada_id_material_fkey FOREIGN KEY (id_material) REFERENCES public.material(id_material);


--
-- TOC entry 4845 (class 2606 OID 192748)
-- Name: entrada entrada_id_proveedor_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.entrada
    ADD CONSTRAINT entrada_id_proveedor_fkey FOREIGN KEY (id_proveedor) REFERENCES public.proveedor(id_proveedor);


--
-- TOC entry 4851 (class 2606 OID 192829)
-- Name: factura_venta factura_venta_id_cliente_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.factura_venta
    ADD CONSTRAINT factura_venta_id_cliente_fkey FOREIGN KEY (id_cliente) REFERENCES public.cliente(id_cliente);


--
-- TOC entry 4852 (class 2606 OID 192834)
-- Name: factura_venta factura_venta_id_lote_salida_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.factura_venta
    ADD CONSTRAINT factura_venta_id_lote_salida_fkey FOREIGN KEY (id_lote_salida) REFERENCES public.lote_salida(id_lote_salida);


--
-- TOC entry 4841 (class 2606 OID 192708)
-- Name: material material_id_categoria_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.material
    ADD CONSTRAINT material_id_categoria_fkey FOREIGN KEY (id_categoria) REFERENCES public.categoria(id_categoria);


--
-- TOC entry 4849 (class 2606 OID 192814)
-- Name: producto producto_id_lote_salida_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.producto
    ADD CONSTRAINT producto_id_lote_salida_fkey FOREIGN KEY (id_lote_salida) REFERENCES public.lote_salida(id_lote_salida);


--
-- TOC entry 4850 (class 2606 OID 192809)
-- Name: producto producto_id_proyecto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.producto
    ADD CONSTRAINT producto_id_proyecto_fkey FOREIGN KEY (id_proyecto) REFERENCES public.proyecto(id_proyecto);


--
-- TOC entry 4846 (class 2606 OID 192770)
-- Name: proyecto proyecto_id_cliente_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto
    ADD CONSTRAINT proyecto_id_cliente_fkey FOREIGN KEY (id_cliente) REFERENCES public.cliente(id_cliente);


--
-- TOC entry 4847 (class 2606 OID 192783)
-- Name: salida salida_id_entrada_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.salida
    ADD CONSTRAINT salida_id_entrada_fkey FOREIGN KEY (id_entrada) REFERENCES public.entrada(id_entrada);


--
-- TOC entry 4848 (class 2606 OID 192788)
-- Name: salida salida_id_proyecto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.salida
    ADD CONSTRAINT salida_id_proyecto_fkey FOREIGN KEY (id_proyecto) REFERENCES public.proyecto(id_proyecto);


--
-- TOC entry 4853 (class 2606 OID 192850)
-- Name: suministra suministra_id_material_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.suministra
    ADD CONSTRAINT suministra_id_material_fkey FOREIGN KEY (id_material) REFERENCES public.material(id_material);


--
-- TOC entry 4854 (class 2606 OID 192845)
-- Name: suministra suministra_id_proveedor_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.suministra
    ADD CONSTRAINT suministra_id_proveedor_fkey FOREIGN KEY (id_proveedor) REFERENCES public.proveedor(id_proveedor);


-- Completed on 2026-06-24 13:34:01

--
-- PostgreSQL database dump complete
--

