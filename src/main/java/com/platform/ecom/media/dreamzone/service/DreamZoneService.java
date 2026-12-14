package com.platform.ecom.media.dreamzone.service;

import com.platform.ecom.media.dreamzone.dto.request.GenerateDreamZoneRequest;
import com.platform.ecom.media.dreamzone.dto.response.DreamZoneCalculationResponse;
import com.platform.ecom.media.dreamzone.dto.response.DreamZoneCountryResponse;
import com.platform.ecom.media.dreamzone.entity.DreamZoneCalculation;
import com.platform.ecom.media.dreamzone.entity.DreamZoneCountry;
import com.platform.ecom.media.dreamzone.repository.DreamZoneCalculationRepository;
import com.platform.ecom.media.dreamzone.repository.DreamZoneCountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DreamZoneService {

    private static final BigDecimal ONE_MILLION = new BigDecimal("1000000");
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    private static final int OUTPUT_SCALE = 6;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    // Exact starting assumptions in JWT!J2:J9. Keep together and versioned.
    private static final BigDecimal J2 = new BigDecimal("0.1");
    private static final BigDecimal J3 = new BigDecimal("3");
    private static final BigDecimal J4 = new BigDecimal("0.1");
    private static final BigDecimal J5 = new BigDecimal("1");
    private static final BigDecimal J6 = new BigDecimal("99");
    private static final BigDecimal J7 = new BigDecimal("0.1");
    private static final BigDecimal J8 = new BigDecimal("0.02");
    private static final BigDecimal J9 = new BigDecimal("0.005");

    private final DreamZoneCountryRepository countryRepository;
    private final DreamZoneCalculationRepository calculationRepository;

    @Transactional(readOnly = true)
    public List<DreamZoneCountryResponse> getCountries() {
        return countryRepository.findAllByActiveTrueOrderByCountryNameAsc()
                .stream().map(this::toCountryResponse).toList();
    }

    @Transactional
    public DreamZoneCalculationResponse generate(
            Long websiteId, String createdBySubject, GenerateDreamZoneRequest request) {

        DreamZoneCountry country = countryRepository.findByIdAndActiveTrue(request.countryId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Dream.ZONE country not found"));

        BigDecimal factor = country.getCountryFactor();
        BigDecimal people = request.peopleMillions();
        BigDecimal sourceVnIt = request.srcVnItMillions();

        // JWT!G1 = A2 * F2 * J9 * 1,000,000
        BigDecimal bbPrice = factor.multiply(sourceVnIt).multiply(J9).multiply(ONE_MILLION);

        // JWT!G2 = E2 * F2 * A2; output is in M€ as labelled in the workbook.
        BigDecimal stateZoneVn = people.multiply(sourceVnIt).multiply(factor);

        // JWT!B11 = 1,000,000 * J2 * B6 * B7; B6=A2 and B7=E2.
        BigDecimal licence = ONE_MILLION.multiply(J2).multiply(factor).multiply(people);
        BigDecimal licenceContract = percentage(licence, J5);
        BigDecimal licenceBbPointOne = percentage(licence, J4);
        BigDecimal licenceFee = licence.multiply(J7);
        BigDecimal licenceIrr = irr(licenceFee, bbPrice);

        // JWT!B12 = B8 * J3 * 1,000,000; B8=G2.
        BigDecimal sale = stateZoneVn.multiply(J3).multiply(ONE_MILLION);
        BigDecimal saleContract = percentage(sale, J5);
        BigDecimal saleBbPointOne = percentage(sale, J4);
        BigDecimal saleFee = sale.multiply(J7);
        BigDecimal saleIrr = irr(saleFee, bbPrice);

        // JWT!B13 and B14 = B8 * 1,000,000.
        BigDecimal iiSrb = stateZoneVn.multiply(ONE_MILLION);
        BigDecimal iiSrbContract = percentage(iiSrb, J5);
        BigDecimal iiSrbBbPointOne = percentage(iiSrb, J4);
        BigDecimal iiSrbFee = iiSrb.multiply(J8);
        BigDecimal iiSrbIrr = irr(iiSrbFee, bbPrice);

        BigDecimal jv = stateZoneVn.multiply(ONE_MILLION);
        BigDecimal jvContract = percentage(jv, J5);
        BigDecimal jvBbPointOne = percentage(jv, J4);
        BigDecimal jvFee = jv.multiply(J8);
        BigDecimal jvIrr = irr(jvFee, bbPrice);

        DreamZoneCalculation entity = new DreamZoneCalculation();
        entity.setWebsiteId(websiteId);
        entity.setCreatedBySubject(createdBySubject);
        entity.setCountry(country);
        entity.setStateName(request.stateName().trim());
        entity.setStateIso(blankToNull(request.stateIso()));
        entity.setCity(blankToNull(request.city()));
        entity.setPeopleMillions(people);
        entity.setSrcVnItMillions(sourceVnIt);

        entity.setBbPriceEur(money(bbPrice));
        entity.setStateZoneVnMillionsEur(money(stateZoneVn));
        entity.setLicenceEurYear(money(licence));
        entity.setLicenceContract1PercentEur(money(licenceContract));
        entity.setLicenceBbFeePoint1PercentEur(money(licenceBbPointOne));
        entity.setLicenceFeeEur(money(licenceFee));
        entity.setLicenceBbIrrPercent(money(licenceIrr));
        entity.setSaleRpEur(money(sale));
        entity.setSaleContract1PercentEur(money(saleContract));
        entity.setSaleBbFeePoint1PercentEur(money(saleBbPointOne));
        entity.setSaleFeeEur(money(saleFee));
        entity.setSaleBbIrrPercent(money(saleIrr));
        entity.setIiSrbEur(money(iiSrb));
        entity.setIiSrbContract1PercentEur(money(iiSrbContract));
        entity.setIiSrbBbFeePoint1PercentEur(money(iiSrbBbPointOne));
        entity.setIiSrbFeeEur(money(iiSrbFee));
        entity.setIiSrbBbIrrPercent(money(iiSrbIrr));
        entity.setJv3021Eur(money(jv));
        entity.setJv3021Contract1PercentEur(money(jvContract));
        entity.setJv3021BbFeePoint1PercentEur(money(jvBbPointOne));
        entity.setJv3021FeeEur(money(jvFee));
        entity.setJv3021BbIrrPercent(money(jvIrr));

        entity.setAssumptionJ2(J2);
        entity.setAssumptionJ3(J3);
        entity.setAssumptionJ4(J4);
        entity.setAssumptionJ5(J5);
        entity.setAssumptionJ6(J6);
        entity.setAssumptionJ7(J7);
        entity.setAssumptionJ8(J8);
        entity.setAssumptionJ9(J9);

        return toCalculationResponse(calculationRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<DreamZoneCalculationResponse> getMyCalculations(Long websiteId, String subject) {
        return calculationRepository
                .findAllByWebsiteIdAndCreatedBySubjectOrderByCreatedAtDesc(websiteId, subject)
                .stream().map(this::toCalculationResponse).toList();
    }

    @Transactional(readOnly = true)
    public DreamZoneCalculationResponse getMyCalculation(Long websiteId, String subject, Long id) {
        DreamZoneCalculation calculation = calculationRepository
                .findByIdAndWebsiteIdAndCreatedBySubject(id, websiteId, subject)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Dream.ZONE calculation not found"));
        return toCalculationResponse(calculation);
    }

    private BigDecimal percentage(BigDecimal amount, BigDecimal percent) {
        return amount.multiply(percent).divide(ONE_HUNDRED, 12, ROUNDING);
    }

    private BigDecimal irr(BigDecimal fee, BigDecimal bbPrice) {
        if (bbPrice.signum() == 0) return BigDecimal.ZERO;
        return fee.multiply(ONE_HUNDRED).divide(bbPrice, 12, ROUNDING);
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(OUTPUT_SCALE, ROUNDING);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private DreamZoneCountryResponse toCountryResponse(DreamZoneCountry country) {
        return new DreamZoneCountryResponse(country.getId(), country.getCountryName(),
                country.getStValue(), country.getUnder15Value(), country.getCountryFactor(),
                country.getPopulationMillions());
    }

    private DreamZoneCalculationResponse toCalculationResponse(DreamZoneCalculation c) {
        DreamZoneCountry country = c.getCountry();
        return new DreamZoneCalculationResponse(
                c.getId(), c.getWebsiteId(), c.getCreatedBySubject(), country.getId(),
                country.getCountryName(), country.getCountryFactor(), country.getPopulationMillions(),
                c.getStateName(), c.getStateIso(), c.getCity(), c.getPeopleMillions(), c.getSrcVnItMillions(),
                c.getBbPriceEur(), c.getStateZoneVnMillionsEur(),
                c.getLicenceEurYear(), c.getLicenceContract1PercentEur(),
                c.getLicenceBbFeePoint1PercentEur(), c.getLicenceFeeEur(), c.getLicenceBbIrrPercent(),
                c.getSaleRpEur(), c.getSaleContract1PercentEur(), c.getSaleBbFeePoint1PercentEur(),
                c.getSaleFeeEur(), c.getSaleBbIrrPercent(),
                c.getIiSrbEur(), c.getIiSrbContract1PercentEur(), c.getIiSrbBbFeePoint1PercentEur(),
                c.getIiSrbFeeEur(), c.getIiSrbBbIrrPercent(),
                c.getJv3021Eur(), c.getJv3021Contract1PercentEur(), c.getJv3021BbFeePoint1PercentEur(),
                c.getJv3021FeeEur(), c.getJv3021BbIrrPercent(),
                c.getAssumptionJ2(), c.getAssumptionJ3(), c.getAssumptionJ4(), c.getAssumptionJ5(),
                c.getAssumptionJ6(), c.getAssumptionJ7(), c.getAssumptionJ8(), c.getAssumptionJ9(),
                c.getModelVersion(), c.getCreatedAt());
    }
}
