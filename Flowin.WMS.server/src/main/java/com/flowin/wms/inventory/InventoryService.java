package com.flowin.wms.inventory;

import com.flowin.wms.area.AreaService;
import com.flowin.wms.bin.Bin;
import com.flowin.wms.bin.BinService;
import com.flowin.wms.cataloguesku.CatalogueSku;
import com.flowin.wms.cataloguesku.CatalogueSkuService;
import com.flowin.wms.exception.EntityNotFoundException;
import com.flowin.wms.exception.InvalidArgumentException;
import com.flowin.wms.exception.NeededEntityDisabledException;
import com.flowin.wms.exception.NotEnoughSpaceException;
import com.flowin.wms.location.Location;
import com.flowin.wms.location.LocationService;
import com.flowin.wms.storageplace.StoragePlaceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InventoryService {
    private final BalanceRepository balanceRepository;
    private final LocationBalanceRepository locationBalanceRepository;
    private final BinService binService;
    private final AreaService areaService;
    private final LocationService locationService;
    private final CatalogueSkuService catalogueSkuService;
    private final StoragePlaceService storagePlaceService;
    private final InventoryMapper mapper;

    public InventoryService(BalanceRepository balRepo, LocationBalanceRepository lbRepo,
                            InventoryMapper iMap, BinService binS, StoragePlaceService sps,
                            AreaService as, LocationService ls, CatalogueSkuService css)
    {
        balanceRepository = balRepo;
        locationBalanceRepository = lbRepo;
        mapper = iMap;
        binService = binS;
        storagePlaceService = sps;
        areaService = as;
        locationService = ls;
        catalogueSkuService = css;
    }

    public List<InventoryDto.InventoryResponse> getInventory()
    {
        return balanceRepository.findAll().stream().map(mapper::balanceToInventoryResponse).toList();
    }

    public Balance getInventoryOfSkuByIdEntity(Integer skuId)
    {
        if (skuId == null || skuId < 1)
            throw new InvalidArgumentException(
                    "ERROR: SkuId was null or less than 1.",
                    "ARGUMENT: SkuId",
                    "PLACED: InventoryService::getInventoryOfSkyByIdEntity"
            );

        var response = balanceRepository.findById(skuId);

        if (response.isEmpty())
            throw new EntityNotFoundException(
                    String.format("ERROR: SkuBalance for sku with id %d not found", skuId),
                    String.format("ENTITY: Balance of sku with id %d", skuId),
                    "PLACED: InventoryService::getInventoryOfSkyByIdEntity"
            );

        return response.get();
    }

    public InventoryDto.InventoryResponse getInventoryOfSkuById(Integer skuId)
    {
        return mapper.balanceToInventoryResponse(getInventoryOfSkuByIdEntity(skuId));
    }

    public List<InventoryDto.LocationInventoryResponse> getBinBalance(Integer binId)
    {
        if (binId == null || binId < 1)
            throw new InvalidArgumentException(
                    "ERROR: binId was null or less than 1.",
                    "ARGUMENT: binId",
                    "PLACED: InventoryService::getBinBalance"
            );

        binService.isBinExists(binId);

        return locationBalanceRepository.getLocationInventory(binId).stream().map(mapper::locationBalanceToInventoryResponse).toList();
//        return locationBalanceRepository.getBinInventory(binId);
    }

    public List<InventoryDto.LocationInventoryResponse> getAreaBalance(Integer areaId)
    {
        if (areaId == null || areaId < 1)
            throw new InvalidArgumentException(
                    "ERROR: areaId was null or less than 1.",
                    "ARGUMENT: areaId",
                    "PLACED: InventoryService::getAreaBalance"
            );

        areaService.isAreaExists(areaId);

        return locationBalanceRepository.getLocationInventory(areaId).stream().map(mapper::locationBalanceToInventoryResponse).toList();
//        return locationBalanceRepository.getBinInventory(binId);
    }
//
//    @Transactional
//    public InventoryDto.LocationInventoryResponse addSkuToBin(Integer binId, InventoryDto.InventoryRequest request)
//    {
//        if (binId == null || binId < 1)
//            throw new InvalidArgumentException(
//                    "ERROR: binId was null or less than 1.",
//                    "ARGUMENT: binId",
//                    "PLACED: InventoryService::addSkuToBin"
//            );
//
//        if (request == null)
//            throw new InvalidArgumentException(
//                    "ERROR: Request was null.",
//                    "ARGUMENT: Request",
//                    "PLACED: InventoryService::addSkuToBin"
//            );
//
//        CatalogueSku sku = catalogueSkuService.getSkuById(request.skuId());
//        Integer neededCount = request.count();
//        Integer neededWeight = sku.getWeight()*neededCount;
//        Integer neededVolume = sku.getVolume()*neededCount;
//
//        if (!sku.getIsActive())
//            throw new NeededEntityDisabledException(
//                    "ERROR: Request`s Sku is deactivated",
//                    String.format("ENTITY: Sku with code %d", sku.getSkuCode()),
//                    "PLACED: InventoryService::addSkuToBin"
//            ) ;
//
//        // TODO BEFORE ADDING SKUS TO BIN HAVE TO CHECK IF THERE AREN'T ANY TASK
//        // ADDING SKUS TO THAT BIN
//        Bin bin = binService.getBinByIdEntity(binId);
//
//        if (!bin.getStoragePlace().getIsActive())
//            throw new NeededEntityDisabledException(
//                    String.format("ERROR: Bin`s storage place with id %d is deactivated", binId),
//                    String.format("ENTITY: Storage place with id %d", binId),
//                    "PLACED: InventoryService::addSkuToBin"
//            );
//
//        if (bin.getMaxVolume() - bin.getOccupiedVolume() < neededVolume)
//            throw new NotEnoughSpaceException(
//                    String.format("ERROR: Not enough free available volume in bin with id %d", binId),
//                    String.format("NOTENOUGHIN: Bin with id %d", binId),
//                    "PLACED: InventoryService::addSkuToBin"
//            );
//
//        if (bin.getMaxCount() - bin.getOccupiedCount() < neededCount)
//            throw new NotEnoughSpaceException(
//                    String.format("ERROR: Not enough free available count in bin with id %d", binId),
//                    String.format("NOTENOUGHIN: Bin with id %d", binId),
//                    "PLACED: InventoryService::addSkuToBin"
//            );
//
//        if (bin.getMaxWeight() - bin.getOccupiedWeight() < neededWeight)
//            throw new NotEnoughSpaceException(
//                    String.format("ERROR: Not enough free available weight in bin with id %d", binId),
//                    String.format("NOTENOUGHIN: Bin with id %d", binId),
//                    "PLACED: InventoryService::addSkuToBin"
//            );
//
//        if (balanceRepository.existsById(sku.getSkuCode()))
//        {
//            Balance itemBalance = balanceRepository.getBySkuId(sku.getSkuCode());
//            itemBalance.increaseCount(neededCount);
//        }
//        else
//        {
//            Balance itemBalance = new Balance(sku, 0, neededCount);
//            balanceRepository.save(itemBalance);
//        }
//
//        LocationBalanceId lbId = new LocationBalanceId(binId, sku.getSkuCode());
//        if (locationBalanceRepository.existsByLocationBalanceId(lbId))
//        {
//            LocationBalance locationBalance = locationBalanceRepository.getByLocationBalanceId(lbId);
//            locationBalance.increaseCount(neededCount);
//        }
//        else
//        {
//            Location location = locationService.getLocationByIdEntity(binId);
//            LocationBalance locationBalance = new LocationBalance(
//                    new LocationBalanceId(binId, sku.getSkuCode()),
//                    location, sku, 0, neededCount);
//
//            locationBalanceRepository.save(locationBalance);
//        }
//
//
//        bin.increaseOccupiedCount(neededCount);
//        bin.increaseOccupiedVolume(neededVolume);
//        bin.increaseOccupiedWeight(neededWeight);
//
//
//        // TODO ADD INTO EVERY HISTORY TABLE THIS UPDATE
//        return mapper.locationBalanceToInventoryResponse(locationBalanceRepository.getByLocationBalanceId(
//                new LocationBalanceId(binId, sku.getSkuCode())));
//    }

    @Transactional
    public InventoryDto.LocationInventoryResponse addSkuToArea(Integer areaId, InventoryDto.InventoryRequest request)
    {
        if (areaId == null || areaId < 1)
            throw new InvalidArgumentException(
                    "ERROR: binId was null or less than 1.",
                    "ARGUMENT: binId",
                    "PLACED: InventoryService::addSkuToArea"
            );

        if (request == null)
            throw new InvalidArgumentException(
                    "ERROR: Request was null.",
                    "ARGUMENT: Request",
                    "PLACED: InventoryService::addSkuToArea"
            );

        CatalogueSku sku = catalogueSkuService.getSkuById(request.skuId());

        if (!sku.getIsActive())
            throw new NeededEntityDisabledException(
                    "ERROR: Request`s Sku is deactivated",
                    String.format("ENTITY: Sku with code %d", sku.getSkuCode()),
                    "PLACED: InventoryService::addSkuToArea"
            ) ;

        if (!areaService.isAreaExists(areaId))
            throw new EntityNotFoundException(
                    "ERROR: Area doesn't exist",
                    String.format("ENTITY: Area with id %d.", areaId),
                    "PLACED: InventoryService::addSkuToArea"
            );

        if (!storagePlaceService.getStoragePlaceById(areaId).isActive())
            throw new NeededEntityDisabledException(
                    String.format("ERROR: Area`s storage place with id %d is deactivated", areaId),
                    String.format("ENTITY: Storage place with id %d", areaId),
                    "PLACED: InventoryService::addSkuToArea"
            );

        if (balanceRepository.existsById(sku.getSkuCode()))
        {
            Balance balance = balanceRepository.getBySkuId(sku.getSkuCode());
            balance.increaseCount(request.count());
        }
        else
        {
            Balance balance = new Balance(sku, 0, request.count());
            balanceRepository.save(balance);
        }

        LocationBalanceId locationBalanceId = new LocationBalanceId(areaId, sku.getSkuCode());
        LocationBalance locationBalance;
        if (locationBalanceRepository.existsByLocationBalanceId(locationBalanceId))
        {
            locationBalance = locationBalanceRepository.getByLocationBalanceId(locationBalanceId);
            locationBalance.increaseCount(request.count());
        }
        else
        {
            Location location = locationService.getLocationByIdEntity(areaId);
            locationBalance = new LocationBalance(locationBalanceId, location,
                    sku, 0, request.count());
            locationBalanceRepository.save(locationBalance);
        }

        return mapper.locationBalanceToInventoryResponse(locationBalance);
    }

    @Transactional
    public InventoryDto.LocationInventoryResponse putawayToBin(Integer areaIdFrom, InventoryDto.RelocateRequest request)
    {

        if (areaIdFrom == null || areaIdFrom < 1)
            throw new InvalidArgumentException(
                    "ERROR: areaIdFrom was null or less than 1.",
                    "ARGUMENT: areaIdFrom",
                    "PLACED: InventoryService::putawayToBin"
            );

        if (request == null)
            throw new InvalidArgumentException(
                    "ERROR: Request was null.",
                    "ARGUMENT: Request",
                    "PLACED: InventoryService::putawayToBin"
            );

        if (request.binIdTo() == null || request.binIdTo() < 1)
            throw new InvalidArgumentException(
                    "ERROR: binId was null or less than 1.",
                    "ARGUMENT: binId",
                    "PLACED: InventoryService::putawayToBin"
            );

        Bin bin = binService.getBinByIdEntity(request.binIdTo());

        if (!bin.getIsActive())
            throw new NeededEntityDisabledException(
                    String.format("ERROR: Bin`s storage place with id %d is deactivated", request.binIdTo()),
                    String.format("ENTITY: Storage place with id %d", request.binIdTo()),
                    "PLACED: InventoryService::putawayToBin"
            );

        CatalogueSku sku = catalogueSkuService.getSkuById(request.skuId());
        Integer neededCount = request.count();
        Integer neededWeight = sku.getWeight()*neededCount;
        Integer neededVolume = sku.getVolume()*neededCount;

        if (!sku.getIsActive())
            throw new NeededEntityDisabledException(
                    "ERROR: Request`s Sku is deactivated",
                    String.format("ENTITY: Sku with code %d", sku.getSkuCode()),
                    "PLACED: InventoryService::putawayToBin"
            ) ;

        if (bin.getMaxVolume() - bin.getOccupiedVolume() < neededVolume)
            throw new NotEnoughSpaceException(
                    String.format("ERROR: Not enough free available volume in bin with id %d", request.binIdTo()),
                    String.format("NOTENOUGHIN: Bin with id %d", request.binIdTo()),
                    "PLACED: InventoryService::putawaySkuToBin"
            );

        if (bin.getMaxCount() - bin.getOccupiedCount() < neededCount)
            throw new NotEnoughSpaceException(
                    String.format("ERROR: Not enough free available count in bin with id %d", request.binIdTo()),
                    String.format("NOTENOUGHIN: Bin with id %d", request.binIdTo()),
                    "PLACED: InventoryService::putawaySkuToBin"
            );

        if (bin.getMaxWeight() - bin.getOccupiedWeight() < neededWeight)
            throw new NotEnoughSpaceException(
                    String.format("ERROR: Not enough free available weight in bin with id %d", request.binIdTo()),
                    String.format("NOTENOUGHIN: Bin with id %d", request.binIdTo()),
                    "PLACED: InventoryService::putawaySkuToBin"
            );

        // doesn't need because that sku already exists in item_balances.
//        balanceRepository.getBySkuId(sku.getSkuCode()).increaseCount(request.count());

        LocationBalanceId lbIdFrom = new LocationBalanceId(areaIdFrom, sku.getSkuCode());

        if (!locationBalanceRepository.existsByLocationBalanceId(lbIdFrom))
            throw new EntityNotFoundException(
                    String.format("ERROR: There isn't location balance for areaFrom with id %d", areaIdFrom),
                    String.format("ENTITY: Location balance for areaFrom with id %d", areaIdFrom),
                    "PLACED: InventoryService::putawaySkuToBin"
            );

        locationBalanceRepository.getByLocationBalanceId(
                new LocationBalanceId(areaIdFrom, sku.getSkuCode())).decreaseCount(neededCount);

        LocationBalanceId lbIdTo = new LocationBalanceId(request.binIdTo(), sku.getSkuCode());
        LocationBalance locationBalanceTo;
        if (locationBalanceRepository.existsByLocationBalanceId(lbIdTo))
        {
            locationBalanceTo = locationBalanceRepository.getByLocationBalanceId(lbIdTo);
            locationBalanceTo.increaseCount(neededCount);
        }
        else
        {
            Location location = locationService.getLocationByIdEntity(request.binIdTo());
            locationBalanceTo = new LocationBalance(lbIdTo,
                    location, sku, 0, neededCount);
            locationBalanceRepository.save(locationBalanceTo);
        }

        bin.increaseOccupiedCount(neededCount);
        bin.increaseOccupiedVolume(neededVolume);
        bin.increaseOccupiedWeight(neededWeight);

        // TODO add this putaway into movement history when it will exist

        return mapper.locationBalanceToInventoryResponse(locationBalanceTo);
    }


    @Transactional
    public InventoryDto.LocationInventoryResponse transferToBin(Integer binIdFrom, InventoryDto.RelocateRequest request)
    {
        if (binIdFrom == null || binIdFrom < 1)
            throw new InvalidArgumentException(
                    "ERROR: binIdFrom was null or less than 1.",
                    "ARGUMENT: binIdFrom",
                    "PLACED: InventoryService::transferToBin"
            );

        if (request == null)
            throw new InvalidArgumentException(
                    "ERROR: Request was null.",
                    "ARGUMENT: Request",
                    "PLACED: InventoryService::transferToBin"
            );

        if (binIdFrom == request.binIdTo())
            throw new InvalidArgumentException(
                    "ERROR: binIdTo and binIdFrom are the same. You can't transfer SKUs to exactly same bin",
                    "ARGUMENT: binIdTo or binIdFrom",
                    "PLACED: InventoryService::transferToBin"
            );

        Bin binTo = binService.getBinByIdEntity(request.binIdTo());
        Bin binFrom = binService.getBinByIdEntity(binIdFrom);

        if (!binTo.getIsActive())
            throw new NeededEntityDisabledException(
                    String.format("ERROR: Bin`s storage place with id %d is deactivated", request.binIdTo()),
                    String.format("ENTITY: Storage place with id %d", request.binIdTo()),
                    "PLACED: InventoryService::transferToBin"
            );

        CatalogueSku sku = catalogueSkuService.getSkuById(request.skuId());
        Integer neededCount = request.count();
        Integer neededWeight = sku.getWeight()*neededCount;
        Integer neededVolume = sku.getVolume()*neededCount;

        if (!sku.getIsActive())
            throw new NeededEntityDisabledException(
                    "ERROR: Request`s Sku is deactivated",
                    String.format("ENTITY: Sku with code %d", sku.getSkuCode()),
                    "PLACED: InventoryService::transferToBin"
            ) ;

        if (binTo.getMaxVolume() - binTo.getOccupiedVolume() < neededVolume)
            throw new NotEnoughSpaceException(
                    String.format("ERROR: Not enough free available volume in bin with id %d", request.binIdTo()),
                    String.format("NOTENOUGHIN: Bin with id %d", request.binIdTo()),
                    "PLACED: InventoryService::transferToBin"
            );

        if (binTo.getMaxCount() - binTo.getOccupiedCount() < neededCount)
            throw new NotEnoughSpaceException(
                    String.format("ERROR: Not enough free available count in bin with id %d", request.binIdTo()),
                    String.format("NOTENOUGHIN: Bin with id %d", request.binIdTo()),
                    "PLACED: InventoryService::transferToBin"
            );

        if (binTo.getMaxWeight() - binTo.getOccupiedWeight() < neededWeight)
            throw new NotEnoughSpaceException(
                    String.format("ERROR: Not enough free available weight in bin with id %d", request.binIdTo()),
                    String.format("NOTENOUGHIN: Bin with id %d", request.binIdTo()),
                    "PLACED: InventoryService::transferToBin"
            );

        // doesn't need because that sku already exists in item_balances.
        // balanceRepository.getBySkuId(sku.getSkuCode()).increaseCount(request.count());

        LocationBalanceId lbIdFrom = new LocationBalanceId(binIdFrom, sku.getSkuCode());

        if (!locationBalanceRepository.existsByLocationBalanceId(lbIdFrom))
            throw new EntityNotFoundException(
                    String.format("ERROR: There isn't location balance for binFrom with id %d", binIdFrom),
                    String.format("ENTITY: Location balance for binFrom with id %d", binIdFrom),
                    "PLACED: InventoryService::transferToBin"
            );

        locationBalanceRepository.getByLocationBalanceId(
                new LocationBalanceId(binIdFrom, sku.getSkuCode())).decreaseCount(neededCount);

        binFrom.decreaseOccupiedCount(neededCount);
        binFrom.decreaseOccupiedVolume(neededVolume);
        binFrom.decreaseOccupiedWeight(neededWeight);

        LocationBalanceId lbIdTo = new LocationBalanceId(request.binIdTo(), sku.getSkuCode());
        LocationBalance locationBalanceTo;
        if (locationBalanceRepository.existsByLocationBalanceId(lbIdTo))
        {
            locationBalanceTo = locationBalanceRepository.getByLocationBalanceId(lbIdTo);
            locationBalanceTo.increaseCount(neededCount);
        }
        else
        {
            Location location = locationService.getLocationByIdEntity(request.binIdTo());
            locationBalanceTo = new LocationBalance(lbIdTo,
                    location, sku, 0, neededCount);
            locationBalanceRepository.save(locationBalanceTo);
        }

        binTo.increaseOccupiedCount(neededCount);
        binTo.increaseOccupiedVolume(neededVolume);
        binTo.increaseOccupiedWeight(neededWeight);

        // TODO add this putaway into movement history when it will exist

        return mapper.locationBalanceToInventoryResponse(locationBalanceTo);
    }
}
