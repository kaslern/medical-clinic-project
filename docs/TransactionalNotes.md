@Transactional umieszczam nad metodą rozpoczynającą operację biznesową, która ma być objęta transakcją. Metody wywoływane wewnętrznie uczestniczą w już otwartej transakcji i nie wymagają własnej adnotacji. Wewnętrzne wywołania omijają proxy, dlatego ich własne ustawienia @Transactional nie są stosowane.

Propagation – określa zachowanie metody transakcyjnej względem już istniejącej transakcji.

REQUIRED (domyślne) – dołącza do istniejącej transakcji lub tworzy nową, jeżeli żadna nie istnieje.

REQUIRES_NEW – zawsze tworzy niezależną transakcję, tymczasowo zawieszając poprzednią. Jej commit jest niezależny od rollbacku poprzedniej transakcji.

Zastosowanie: zapisywanie historii nieudanych operacji, która ma przetrwać rollback głównej operacji.

Pułapki: self-invocation omijające Spring Proxy oraz zapotrzebowanie na dodatkowe połączenie z bazą.